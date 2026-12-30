package com.tynet.frame.prj;

import com.tynet.saas.common.hessian.IAppProperties;
import com.tynet.saas.common.hessian.IStartUp;
import com.tynet.saas.common.service.adapter.IAppPropertiesAdapter;
import com.tynet.saas.common.util.DateUtils;
import com.tynet.saas.common.util.ExceptionUtil;
import com.tynet.saas.common.util.StringUtils;
import lombok.AccessLevel;
import lombok.Data;
import lombok.Getter;
import org.apache.commons.io.FileUtils;
import org.jetbrains.annotations.Nullable;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;
import org.springframework.validation.annotation.Validated;

import javax.validation.constraints.NotBlank;
import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 程序配置属性
 * <p>
 * {@link javax.validation.constraints.NotEmpty} - 用在集合上面(不能注释枚举)
 * {@link javax.validation.constraints.NotBlank} - Accepts {@code CharSequence}.
 * {@link javax.validation.constraints.NotNull} - 不能为{@code null}
 * </p>
 *
 * @author Created by 思伟 on 2021/12/2
 */
@Data
@Validated
@Primary
@Component
@ConfigurationProperties(prefix = ApplicationProperties.APPLICATION_CONFIG_PREFIX)
public class ApplicationProperties
        extends IAppPropertiesAdapter
        implements IAppProperties, IStartUp {
    /**
     * 程序配置属性前缀
     */
    public static final String APPLICATION_CONFIG_PREFIX = "application";

    /**
     * 启动时间戳
     */
    static final long START_UP_TIMESTAMP = DateUtils.currentTimestamp();

    /**
     * 调试模式
     */
    @Nullable
    private Boolean debug;

    /**
     * 客户端唯一标识
     */
    @Nullable
    private String clientId;

    /**
     * 程序名称
     */
    @NotBlank
    private String name;

    /**
     * 版本号
     */
    @NotBlank
    private String version;

    /**
     * 主页
     */
    @Nullable
    private String url;

    /**
     * 域名
     */
    @NotBlank
    private String domain;

    /**
     * 系统本地存储根路径，绝对路径
     * <p>Defaults 系统临时目录
     */
    private String storagePath = FileUtils.getTempDirectoryPath();

    /**
     * 缓存配置
     */
    private final ExtendCacheConfig cacheConfig = new ExtendCacheConfig();

    private final Mvc mvc = new Mvc();

    @Override
    public String getClientId() {
        // 默认取应用程序启动时间戳
        return StringUtils.defaultIfBlank(clientId, String.valueOf(START_UP_TIMESTAMP));
    }

    @Override
    public boolean isDebugMode() {
        return Boolean.TRUE.equals(debug);
    }

    @Override
    public void startUp() throws Exception {
        // call itself
        this.init();
    }

    /**
     * 执行初始化操作
     */
    public void init() {
        // 原子性操作
        if (!initialized.compareAndSet(false, true)) {
            return;
        }
        Assert.hasText(this.getStoragePath(), "本地存储根路径不能为空");
        try {
            // 创建父级文件夹
            FileUtils.forceMkdir(FileUtils.getFile(this.getStoragePath()));
        } catch (IOException e) {
            // 适配抛出运行时异常
            throw ExceptionUtil.wrapRuntimeException(e);
        }
        Assert.isTrue(FileUtils.getFile(this.getStoragePath()).exists(), "本地存储根路径必须存在");
    }

    /**
     * 自定义配置扩展
     */
    @Data
    public static class ExtendCacheConfig extends IAppProperties.CacheConfig implements Serializable {
        private static final long serialVersionUID = 1L;

        /**
         * 缓存前缀
         */
        private String cachePrefix;

    }

    /**
     * Mvc配置
     */
    @Data
    public static class Mvc {

        private final List<ViewResolver> viewResolvers = new ArrayList<>();

        private List<Cors> cors = Collections.singletonList(new Cors());

        /**
         * 自定义简单响应自动控制器
         */
        @Data
        public static class ViewResolver {

            /**
             * URL路径（或模式）
             * <p>Patterns such as {@code "/admin/**"} or {@code "/articles/{name:\\w+}"}
             */
            private String urlPath;

            /**
             * 视图名称
             */
            private String viewName;

        }

        /**
         * CORS跨域配置
         */
        @Data
        public static class Cors {
            /**
             * Wildcard representing <em>all</em> origins, methods, or headers.
             */
            public static final String ALL = "*";

            /**
             * 允许跨域访问的来源
             */
            @Nullable
            private List<String> allowedOrigins;

            /**
             * 允许跨域访问的来源模式
             */
            @Nullable
            private List<String> allowedOriginPatterns;

            /**
             * 允许跨域的请求头
             */
            private List<String> allowedHeaders = Collections.singletonList(ALL);

            /**
             * 允许跨域的请求方法
             */
            private List<HttpMethod> allowedMethods = Collections.unmodifiableList(Arrays.asList(
                    HttpMethod.GET, HttpMethod.HEAD, HttpMethod.POST,
                    HttpMethod.PUT, HttpMethod.DELETE, HttpMethod.OPTIONS));

            /**
             * 是否支持用户凭据
             */
            @Nullable
            private Boolean allowCredentials;

            /**
             * 请求的响应时间 - 单位：秒
             */
            private Long maxAge = 3600L;

            /**
             * 路径模式
             */
            @NotBlank
            private String pathPattern = "/**";
        }

    }

    /**
     * 是否已初始化完成
     *
     * @return boolean
     */
    public final boolean isInitialized() {
        return Boolean.TRUE.equals(initialized.get());
    }

    /**
     * 初始化标识
     */
    @Getter(AccessLevel.NONE)
    protected final AtomicBoolean initialized = new AtomicBoolean(false);

}
