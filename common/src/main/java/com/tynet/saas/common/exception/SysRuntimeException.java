package com.tynet.saas.common.exception;

/**
 * 自定义系统运行时异常
 *
 * @author Created by 思伟 on 2021/4/25
 */
public class SysRuntimeException extends BaseRuntimeException {
    private static final long serialVersionUID = 1L;

    public SysRuntimeException(String message) {
        super(message);
    }

    public SysRuntimeException(String message, Throwable cause) {
        super(message, cause);
    }

    public SysRuntimeException(Throwable cause) {
        super(cause);
    }

    public SysRuntimeException(String code, String message) {
        super(code, message);
    }

    public SysRuntimeException(String code, String message, Throwable cause) {
        super(code, message, cause);
    }

}
