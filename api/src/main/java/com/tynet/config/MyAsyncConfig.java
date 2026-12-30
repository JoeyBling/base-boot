package com.tynet.config;

import com.tynet.saas.common.handler.LoggingAsyncUncaughtExceptionHandler;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.boot.task.TaskExecutorCustomizer;
import org.springframework.boot.task.TaskSchedulerCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * 自定义异步配置类
 * <p>
 * <br>{@link org.springframework.aop.interceptor.AsyncExecutionInterceptor#getDefaultExecutor} 获取默认执行器
 * <br>默认执行器名称 {@link org.springframework.aop.interceptor.AsyncExecutionAspectSupport#DEFAULT_TASK_EXECUTOR_BEAN_NAME}
 * <br>{@linkplain org.springframework.core.task.SimpleAsyncTaskExecutor 简单异步TaskExecutor}
 * </p>
 *
 * @author Created by 思伟 on 2020/7/13
 */
@Configuration
@EnableAsync(proxyTargetClass = true)
public class MyAsyncConfig implements AsyncConfigurer {

    /**
     * 自定义线程池配置
     */
    @Bean
    public TaskExecutorCustomizer taskExecutorCustomizer() {
        return executor -> {
        };
    }

    /**
     * 自定义调度线程池配置
     */
    @Bean
    public TaskSchedulerCustomizer taskSchedulerCustomizer() {
        return scheduler -> {
        };
    }

    /**
     * {@inheritDoc} <p>异常处理器
     */
    @Override
    public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
        return new LoggingAsyncUncaughtExceptionHandler();
    }

}
