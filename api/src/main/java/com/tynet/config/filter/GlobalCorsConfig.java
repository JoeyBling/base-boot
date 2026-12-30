package com.tynet.config.filter;

import com.tynet.frame.prj.ApplicationProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.stream.Collectors;

/**
 * 全局CORS跨域请求安全配置
 *
 * @author Created by 思伟 on 2019/12/25
 */
@Configuration
public class GlobalCorsConfig {
    protected final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Bean
    @ConditionalOnMissingBean(CorsFilter.class)
    public FilterRegistrationBean<CorsFilter> corsFilter(ApplicationProperties applicationProperties) {
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        for (ApplicationProperties.Mvc.Cors cors : applicationProperties.getMvc().getCors()) {
            CorsConfiguration corsConfiguration = new CorsConfiguration();
            corsConfiguration.setAllowedOrigins(cors.getAllowedOrigins());
            corsConfiguration.setAllowedOriginPatterns(cors.getAllowedOriginPatterns());
            corsConfiguration.setAllowedHeaders(cors.getAllowedHeaders());
            corsConfiguration.setAllowedMethods(
                    cors.getAllowedMethods().stream().map(Enum::name).collect(Collectors.toList()));
            corsConfiguration.setAllowCredentials(cors.getAllowCredentials());
            corsConfiguration.setMaxAge(cors.getMaxAge());
            // 应用默认设置
            corsConfiguration.applyPermitDefaultValues();
            corsConfiguration.validateAllowCredentials();
            source.registerCorsConfiguration(cors.getPathPattern(), corsConfiguration);
            logger.info("跨域拦截配置init success - [{}]", cors);
        }
        FilterRegistrationBean<CorsFilter> registration =
                new FilterRegistrationBean<>(new CorsFilter(source));
        registration.setOrder(1);
        return registration;
    }

}
