package com.transactionsystem.bootstrap.architecture;

import com.transactionsystem.TransactionSystemApplication;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * ArchUnit 架构测试：禁止 application 包依赖 infrastructure（保持端口向内）。
 */
@AnalyzeClasses(packagesOf = TransactionSystemApplication.class, importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureRulesTest {

    /** application 层不得依赖 infrastructure（由适配器反向依赖端口）。 */
    @ArchTest
    static final ArchRule applicationMustNotDependOnInfrastructure =
            noClasses().that().resideInAPackage("..application..")
                    .should().dependOnClassesThat().resideInAPackage("..infrastructure..");
}
