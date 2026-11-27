package io.hehe.modules.sec.config;

import io.hehe.common.xss.XssFilter;
import jakarta.servlet.DispatcherType;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;


/**
 * Filter配置
 *
 * @author xiaoc
 */
@Configuration
public class FilterConfig {

    @Bean
    public FilterRegistrationBean<XssFilter> xssFilterRegistration() {
        FilterRegistrationBean<XssFilter> registration = new FilterRegistrationBean<>();
        registration.setDispatcherTypes(DispatcherType.REQUEST);
        registration.setFilter(new XssFilter());
        registration.addUrlPatterns("/*");
        registration.setName("xssFilter");
        registration.setOrder(Integer.MAX_VALUE);
        return registration;
    }

    /**
     * CORS 白名单过滤器：仅放行配置中声明的来源。
     * <p>未配置 allowed-origins 时不产生任何 CORS 响应头（等同关闭跨域）。</p>
     */
    @Bean
    public FilterRegistrationBean<CorsFilter> corsFilterRegistration(HeheCorsProperties corsProperties) {
        FilterRegistrationBean<CorsFilter> registration = new FilterRegistrationBean<>();

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        if (!corsProperties.getAllowedOrigins().isEmpty()) {
            CorsConfiguration config = new CorsConfiguration();
            config.setAllowedOrigins(corsProperties.getAllowedOrigins());
            config.setAllowCredentials(true);
            config.addAllowedMethod(CorsConfiguration.ALL);
            config.addAllowedHeader(CorsConfiguration.ALL);
            config.setMaxAge(3600L);
            source.registerCorsConfiguration("/**", config);
        }

        registration.setFilter(new CorsFilter(source));
        registration.addUrlPatterns("/*");
        registration.setName("corsFilter");
        registration.setOrder(0);
        return registration;
    }
}
