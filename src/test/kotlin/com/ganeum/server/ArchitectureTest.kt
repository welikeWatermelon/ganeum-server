package com.ganeum.server

import com.tngtech.archunit.core.importer.ImportOption
import com.tngtech.archunit.junit.AnalyzeClasses
import com.tngtech.archunit.junit.ArchTest
import com.tngtech.archunit.lang.ArchRule
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses
import com.tngtech.archunit.library.Architectures.layeredArchitecture
import com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices

/** README의 구조 규칙. 어기면 테스트가 실패한다. */
@AnalyzeClasses(packages = ["com.ganeum.server"], importOptions = [ImportOption.DoNotIncludeTests::class])
class ArchitectureTest {
    @ArchTest
    val layers: ArchRule = layeredArchitecture().consideringOnlyDependenciesInLayers()
        .layer("controller").definedBy("..controller..")
        .layer("scheduler").definedBy("..scheduler..")
        .layer("service").definedBy("..service..")
        .layer("repository").definedBy("..repository..")
        .layer("config").definedBy("..config..")
        .whereLayer("controller").mayNotBeAccessedByAnyLayer()
        .whereLayer("scheduler").mayNotBeAccessedByAnyLayer()
        .whereLayer("service").mayOnlyBeAccessedByLayers("controller", "scheduler")
        .whereLayer("repository").mayOnlyBeAccessedByLayers("service", "repository", "config")

    @ArchTest
    val domainKnowsNoOtherLayer: ArchRule = noClasses().that().resideInAPackage("..domain..")
        .should().dependOnClassesThat().resideInAnyPackage("..controller..", "..service..", "..repository..", "..dto..", "..config..")

    @ArchTest
    val globalKnowsNoFeature: ArchRule = noClasses().that().resideInAPackage("..global..")
        .should().dependOnClassesThat().resideInAnyPackage("..puzzle..", "..visit..", "..word..")

    @ArchTest
    val noCyclesBetweenFeatures: ArchRule = slices().matching("com.ganeum.server.(*)..").should().beFreeOfCycles()
}
