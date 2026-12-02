package org.ikigaidigital.architecture

import com.tngtech.archunit.core.importer.ImportOption
import com.tngtech.archunit.junit.AnalyzeClasses
import com.tngtech.archunit.junit.ArchTest
import com.tngtech.archunit.lang.ArchRule
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses
import com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices
import org.ikigaidigital.TimeDeposit
import org.ikigaidigital.TimeDepositCalculator

@AnalyzeClasses(
    packages = ["org.ikigaidigital"],
    importOptions = [ImportOption.DoNotIncludeTests::class]
)
class HexagonalArchitectureTest {

    @ArchTest
    val domainMustRemainFrameworkAndLayerIndependent: ArchRule = noClasses()
        .that().resideInAPackage("..domain..")
        .should().dependOnClassesThat().resideInAnyPackage(
            "..application..",
            "..infrastructure..",
            "org.springframework..",
            "jakarta..",
            "java.sql..",
            "com.fasterxml.jackson..",
            "io.swagger.."
        )

    @ArchTest
    val sharedDomainContractsMustRemainFrameworkIndependent: ArchRule = noClasses()
        .that().haveFullyQualifiedName(TimeDeposit::class.java.name)
        .or().haveFullyQualifiedName(TimeDepositCalculator::class.java.name)
        .should().dependOnClassesThat().resideInAnyPackage(
            "..application..",
            "..infrastructure..",
            "org.springframework..",
            "jakarta..",
            "java.sql..",
            "com.fasterxml.jackson.."
        )

    @ArchTest
    val applicationMustNotDependOnInfrastructureOrFrameworks: ArchRule = noClasses()
        .that().resideInAPackage("..application..")
        .should().dependOnClassesThat().resideInAnyPackage(
            "..infrastructure..",
            "org.springframework..",
            "jakarta..",
            "java.sql..",
            "com.fasterxml.jackson..",
            "io.swagger.."
        )

    @ArchTest
    val inboundRestAdapterMustDependOnlyOnInboundPortsNotConcreteServices: ArchRule = noClasses()
        .that().resideInAPackage("..infrastructure.adapter.inbound.rest..")
        .should().dependOnClassesThat().resideInAPackage("..application.service..")

    @ArchTest
    val inboundAdaptersMustNotDependOnOutboundAdapters: ArchRule = noClasses()
        .that().resideInAPackage("..infrastructure.adapter.inbound..")
        .should().dependOnClassesThat().resideInAPackage("..infrastructure.adapter.outbound..")

    @ArchTest
    val outboundAdaptersMustNotDependOnInboundAdapters: ArchRule = noClasses()
        .that().resideInAPackage("..infrastructure.adapter.outbound..")
        .should().dependOnClassesThat().resideInAPackage("..infrastructure.adapter.inbound..")

    @ArchTest
    val applicationPortsMustNotDependOnServices: ArchRule = noClasses()
        .that().resideInAPackage("..application.port..")
        .should().dependOnClassesThat().resideInAPackage("..application.service..")

    @ArchTest
    val topLevelArchitecturePackagesMustBeFreeOfCycles: ArchRule = slices()
        .matching("org.ikigaidigital.(*)..")
        .should().beFreeOfCycles()
}
