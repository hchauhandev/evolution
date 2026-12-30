package io.github.hchauhandev.evolution;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/** Guards the direction of dependencies described in docs/plan/PLAN.md, section 4. */
@AnalyzeClasses(packages = "io.github.hchauhandev.evolution", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTests {

    @ArchTest
    static final ArchRule domainIsPlainJava = noClasses()
            .that()
            .resideInAPackage("..evolution.domain..")
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage("org.springframework..", "jakarta..", "java.sql..", "javax.sql..", "org.hibernate..")
            .because("the rules of the product must be testable without a framework, a database or the web");

    @ArchTest
    static final ArchRule domainKnowsNoOtherLayer = noClasses()
            .that()
            .resideInAPackage("..evolution.domain..")
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage("..evolution.web..", "..evolution.application..", "..evolution.adapters..")
            .because("everything may depend on the domain, never the other way round");

    @ArchTest
    static final ArchRule applicationDoesNotKnowTheWeb = noClasses()
            .that()
            .resideInAPackage("..evolution.application..")
            .should()
            .dependOnClassesThat()
            .resideInAPackage("..evolution.web..")
            .because("a use case must not care who calls it");

    @ArchTest
    static final ArchRule onlyTheGroqAdapterKnowsGroq = noClasses()
            .that()
            .resideOutsideOfPackage("..evolution.adapters.groq..")
            .should()
            .dependOnClassesThat()
            .resideInAPackage("..evolution.adapters.groq..")
            .because("another provider must be able to take its place without a change anywhere else");
}
