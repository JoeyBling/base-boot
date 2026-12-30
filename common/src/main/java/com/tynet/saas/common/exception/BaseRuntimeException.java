package com.tynet.saas.common.exception;

import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.tynet.saas.common.util.StringUtils;

/**
 * 自定义异常抽象类
 * <p>
 * 系统中的异常类都要继承自这个父类
 * 运行时异常 {@link RuntimeException}
 * </p>
 *
 * @author Created by 思伟 on 2020/4/10
 */
public abstract class BaseRuntimeException extends RuntimeException implements MyException {
    private static final long serialVersionUID = 1L;

    /**
     * 自定义错误码
     */
    @lombok.Getter
    protected String code;

    @Override
    public final String getErrorCode() {
        return StringUtils.defaultIfEmpty(this.code, MyException.super.getErrorCode());
    }

    @Override
    public String getMsg() {
        return super.getMessage();
    }

    /**
     * {@inheritDoc}
     * <p>防止自引用循环.
     */
    @Override
    @JSONField(serialize = false, deserialize = false)
    @JsonIgnore
    public Throwable getException() {
        return this;
        // return Optional.ofNullable(this.getCause()).orElse(this);
    }

    /**
     * call super
     */
    public BaseRuntimeException(String message) {
        super(message);
    }

    /**
     * call super
     */
    public BaseRuntimeException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * call super
     */
    public BaseRuntimeException(Throwable cause) {
        super(cause);
    }

    public BaseRuntimeException(String code, String message) {
        super(message);
        this.code = code;
    }

    public BaseRuntimeException(String code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
    }

}
