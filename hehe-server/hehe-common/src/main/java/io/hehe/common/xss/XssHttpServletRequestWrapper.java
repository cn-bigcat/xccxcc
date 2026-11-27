package io.hehe.common.xss;

import cn.hutool.core.io.IoUtil;
import cn.hutool.core.util.StrUtil;
import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 对请求参数与 JSON 请求体执行 XSS 清洗的请求包装器。
 *
 * @author xiaoc
 */
public class XssHttpServletRequestWrapper extends HttpServletRequestWrapper {

    public XssHttpServletRequestWrapper(HttpServletRequest request) {
        super(request);
    }

    @Override
    public ServletInputStream getInputStream() throws IOException {
        // 仅处理 JSON 请求体
        if (!isJsonContent()) {
            return super.getInputStream();
        }

        String json = IoUtil.readUtf8(super.getInputStream());
        if (StrUtil.isBlank(json)) {
            return super.getInputStream();
        }

        String cleaned = XssUtils.filter(json);
        ByteArrayInputStream buffer = new ByteArrayInputStream(cleaned.getBytes(StandardCharsets.UTF_8));
        return new ServletInputStream() {
            @Override
            public boolean isFinished() {
                return true;
            }

            @Override
            public boolean isReady() {
                return true;
            }

            @Override
            public void setReadListener(ReadListener listener) {
            }

            @Override
            public int read() {
                return buffer.read();
            }
        };
    }

    @Override
    public String getParameter(String name) {
        String value = super.getParameter(name);
        return StrUtil.isNotBlank(value) ? XssUtils.filter(value) : value;
    }

    @Override
    public String[] getParameterValues(String name) {
        String[] values = super.getParameterValues(name);
        if (values == null) {
            return null;
        }

        String[] cleaned = new String[values.length];
        for (int i = 0; i < values.length; i++) {
            cleaned[i] = XssUtils.filter(values[i]);
        }
        return cleaned;
    }

    @Override
    public Map<String, String[]> getParameterMap() {
        Map<String, String[]> result = new LinkedHashMap<>();
        super.getParameterMap().forEach((key, values) -> result.put(key, getParameterValues(key)));
        return result;
    }

    @Override
    public String getHeader(String name) {
        String value = super.getHeader(name);
        return StrUtil.isNotBlank(value) ? XssUtils.filter(value) : value;
    }

    private boolean isJsonContent() {
        String contentType = super.getHeader(HttpHeaders.CONTENT_TYPE);
        return StrUtil.startWithIgnoreCase(contentType, MediaType.APPLICATION_JSON_VALUE);
    }
}
