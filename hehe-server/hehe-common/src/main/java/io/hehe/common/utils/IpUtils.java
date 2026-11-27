package io.hehe.common.utils;

import cn.hutool.core.util.StrUtil;
import jakarta.servlet.http.HttpServletRequest;

/**
 * 客户端 IP 解析。
 *
 * @author xiaoc
 */
public final class IpUtils {
    /**
     * 反向代理可能写入真实 IP 的请求头（按优先级排列）
     */
    private static final String[] PROXY_IP_HEADERS = {
            "X-Forwarded-For",
            "Proxy-Client-IP",
            "WL-Proxy-Client-IP",
            "HTTP_CLIENT_IP",
            "HTTP_X_FORWARDED_FOR"
    };

    private static final String UNKNOWN = "unknown";

    private IpUtils() {
    }

    /**
     * 获取客户端真实 IP。
     * <p>多级反向代理场景下，X-Forwarded-For 是逗号分隔的 IP 链，取第一个非 unknown 的有效地址；直连场景回退到 RemoteAddr。</p>
     *
     * @param request 当前请求
     * @return 客户端 IP
     */
    public static String getIpAddr(HttpServletRequest request) {
        for (String header : PROXY_IP_HEADERS) {
            for (String candidate : StrUtil.nullToEmpty(request.getHeader(header)).split(",")) {
                String ip = candidate.trim();
                if (StrUtil.isNotEmpty(ip) && !UNKNOWN.equalsIgnoreCase(ip)) {
                    return ip;
                }
            }
        }
        return request.getRemoteAddr();
    }
}
