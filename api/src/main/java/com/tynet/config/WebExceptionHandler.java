package com.tynet.config;

import org.springframework.core.annotation.Order;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * 内置异常处理器
 *
 * @author Created by 思伟 on 2023/11/24
 * @deprecated 弃用，仅仅标记而已
 */
@Deprecated
// @ControllerAdvice
@Order(0)
public class WebExceptionHandler extends ResponseEntityExceptionHandler {

}
