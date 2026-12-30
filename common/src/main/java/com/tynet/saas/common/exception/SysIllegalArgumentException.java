package com.tynet.saas.common.exception;

/**
 * 自定义系统入参错误
 *
 * @author Created by 思伟 on 2020/12/21
 */
public class SysIllegalArgumentException extends BaseRuntimeException {
    private static final long serialVersionUID = 1L;

    public SysIllegalArgumentException(String message) {
        super(message);
    }

    public SysIllegalArgumentException(String message, Throwable cause) {
        super(message, cause);
    }

    public SysIllegalArgumentException(Throwable cause) {
        super(cause);
    }

    public SysIllegalArgumentException(String code, String message) {
        super(code, message);
    }

    public SysIllegalArgumentException(String code, String message, Throwable cause) {
        super(code, message, cause);
    }

}
