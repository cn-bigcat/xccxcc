package io.hehe.modules.sec.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 跨域白名单配置（hehe.cors.allowed-origins）
 *
 * @author xiaoc
 */
@Component
@ConfigurationProperties(prefix = "hehe.cors")
public class HeheCorsProperties {
    /**
     * 允许跨域的来源白名单（协议+域名+端口），为空则不放行任何跨域请求
     */
    private List<String> allowedOrigins = new ArrayList<>();

    public List<String> getAllowedOrigins() {
        return allowedOrigins;
    }

    public void setAllowedOrigins(List<String> allowedOrigins) {
        this.allowedOrigins = allowedOrigins;
    }
}
