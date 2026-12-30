package com.tynet.config.filter;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Strings;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.util.Assert;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.annotation.WebInitParam;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 防止XSS攻击的过滤器
 *
 * @author Created by 思伟 on 2019/12/25
 */
@Order(2)
@WebFilter(initParams = {
        @WebInitParam(name = XssFilter.PARAM_NAME_EXCLUSIONS, value = XssFilter.PARAM_VALUE_EXCLUSIONS),
}, filterName = "xssFilter", urlPatterns = {
        "/*",
})
public class XssFilter implements Filter {
    /** 排除路径初始化参数名 */
    public static final String PARAM_NAME_EXCLUSIONS = "exclusions";

    /** 默认排除路径，多个路径以逗号分隔 */
    public static final String PARAM_VALUE_EXCLUSIONS =
            "/**/*.html,/**/*.css,/**/*.js,/**/*.map,/**/*.png,/**/*.jpg,/**/*.jpeg"
                    + ",/**/*.gif,/**/*.svg,/**/*.ico,/**/*.webp,/**/*.woff,/**/*.woff2,/**/*.ttf";

    /** 跳过过滤的请求头 */
    public static final String HEADER_DISABLE_XSS = "X-Disable-XSS";

    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final org.springframework.util.AntPathMatcher pathMatcher =
            new org.springframework.util.AntPathMatcher();
    private List<String> excludePaths = Collections.emptyList();

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        Assert.notNull(filterConfig, "FilterConfig must not be null");
        excludePaths = Optional.ofNullable(filterConfig.getInitParameter(PARAM_NAME_EXCLUSIONS))
                .map(s -> Arrays.stream(StringUtils.split(s, ","))
                        .map(String::trim)
                        .filter(StringUtils::isNotBlank)
                        .distinct()
                        .collect(Collectors.toList()))
                .orElseGet(Collections::emptyList);
        Assert.isTrue(excludePaths.stream().allMatch(path -> path.startsWith("/")),
                "XSS exclusions must use application paths, for example /callback/**");
        logger.info("WebFilter->[{}] init success...", filterConfig.getFilterName());
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        if (!(request instanceof HttpServletRequest) || !(response instanceof HttpServletResponse)) {
            throw new ServletException(
                    String.format("%s just supports HTTP requests", this.getClass().getSimpleName()));
        }

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        if ("OPTIONS".equals(httpRequest.getMethod())
                || "true".equalsIgnoreCase(httpRequest.getHeader(HEADER_DISABLE_XSS))
                || isExcludedPath(httpRequest)) {
            chain.doFilter(httpRequest, response);
            return;
        }
        chain.doFilter(new XssHttpServletRequestWrapper(httpRequest), response);
    }

    /** 判断请求路径是否匹配排除规则 */
    private boolean isExcludedPath(HttpServletRequest request) {
        if (excludePaths.isEmpty()) {
            return false;
        }
        // 优先使用容器解析后的应用内路径
        String path = StringUtils.defaultIfEmpty(
                request.getServletPath() + StringUtils.defaultString(request.getPathInfo()),
                Strings.CS.removeStart(request.getRequestURI(), request.getContextPath()));
        return excludePaths.stream().anyMatch(pattern -> pathMatcher.match(pattern, path));
    }

}
