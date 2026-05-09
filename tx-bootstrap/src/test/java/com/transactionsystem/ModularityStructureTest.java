package com.transactionsystem;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

/**
 * Spring Modulith：校验模块化单体包结构与依赖规则。
 */
class ModularityStructureTest {

    /** 执行 Spring Modulith verify()，模块边界违规会导致测试失败。 */
    @Test
    void verifyModularMonolith() {
        ApplicationModules.of(TransactionSystemApplication.class).verify();
    }
}
