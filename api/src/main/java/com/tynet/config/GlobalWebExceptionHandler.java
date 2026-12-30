package com.tynet.config;

import com.alibaba.fastjson.JSONObject;
import com.tynet.App;
import com.tynet.saas.common.constant.ResponseCodeConst;
import com.tynet.saas.common.exception.BaseRuntimeException;
import com.tynet.saas.common.exception.MyException;
import com.tynet.saas.common.hessian.IAppProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.web.ErrorProperties;
import org.springframework.boot.autoconfigure.web.ServerProperties;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import javax.servlet.http.HttpServletRequest;
import java.util.Objects;

/**
 * 全局（默认）异常处理器
 * <p>参考：
 * {@link org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler}
 *
 * @author Created by 思伟 on 2021/1/6
 */
@RestControllerAdvice(basePackageClasses = {
        App.class
})
public class GlobalWebExceptionHandler {
    protected final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    protected IAppProperties appProperties;

    /**
     * web错误处理的配置属性
     */
    private final ErrorProperties errorProperties;

    /**
     * default constructor
     *
     * @param serverProperties 服务配置
     */
    public GlobalWebExceptionHandler(ServerProperties serverProperties) {
        // 特殊处理
        this.errorProperties = serverProperties.getError();
    }

    /**
     * 自定义异常处理
     *
     * @param ex      the exception to handle.
     * @param request 当前请求
     */
    @ExceptionHandler(BaseRuntimeException.class)
    public Object handleMyException(MyException ex, HttpServletRequest request) {
        logger.error("系统异常出错：" + ex.toString(), ex);
        return new JSONObject(true)
                .fluentPut("code", ex.getErrorCode())
                .fluentPut("succ", false)
                .fluentPut("msg", Objects.toString(ex.getMsg(), "系统异常，请联系管理员处理"));
    }

    /**
     * 默认异常处理
     *
     * @deprecated TODO 需同步HTTP状态码
     */
    @ExceptionHandler(value = Throwable.class)
    public JSONObject defaultExceptionHandle(Throwable exception) {
        // 记录异常日志
        logger.error("捕获到未处理的系统异常：{}", exception.getMessage(), exception);
        return new JSONObject(true)
                .fluentPut("code", ResponseCodeConst.ERROR_SYSTEM)
                .fluentPut("succ", false)
                .fluentPut("msg", "系统异常，请联系管理员处理");
    }

}
