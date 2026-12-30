package com.tynet.module.base.constant;

import com.tynet.saas.common.constant.ResponseCodeConst;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 自定义错误代码
 * <p>
 * 参考：阿里巴巴 - 《Java开发手册》 - 错误码列表
 * </p>
 *
 * @author Created by 思伟 on 2021/1/15
 */
public final class MyResponseCodeConst extends ResponseCodeConst {

    /**
     * 合理用药模块全局异常
     */
    public static final String ERROR_RATIONAL_DRUG = "A8888";

    /**
     * 验证码模块全局异常
     */
    public static final String ERROR_CAPTCHA = "A0240";

    /**
     * 错误码对应的消息
     */
    public static final Map<String, String> ERR_MSG_MAP;

    static {
        final Map<String, String> map = new LinkedHashMap<>(ResponseCodeConst.ERR_MSG_MAP);
        map.put(ERROR_RATIONAL_DRUG, "合理用药检查异常");
        map.put(ERROR_CAPTCHA, "验证码异常");
        ERR_MSG_MAP = Collections.unmodifiableMap(map);
    }

}
