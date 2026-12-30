package com.tynet.test;

import com.tynet.base.BaseAppTest;
import org.junit.jupiter.api.Test;

/**
 * 日志测试
 *
 * @author Created by 思伟 on 2024/3/6
 */
public class LoggerTest extends BaseAppTest {

    @Test
    public void julLogger() {
        final java.util.logging.Logger julLogger = java.util.logging.Logger.getLogger(this.getClass().getName());
        julLogger.info("just_test");
    }

}
