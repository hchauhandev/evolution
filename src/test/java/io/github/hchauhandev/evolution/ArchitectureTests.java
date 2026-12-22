package io.github.hchauhandev.evolution;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/** Guards the direction of dependencies described in docs/plan/PLAN.md, section 4. */
@AnalyzeClasses(packages = "io.github.hchauhandev.evolution", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTests {

    // The empty layers are allowed only until chunk 1's first classes exist.
    @ArchTest
    static final ArchRule domainIsPlainJava = noClasses()
            .that()
            .resideInAPackage("..evolution.domain..")
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage("org.springframework..", "jakarta..", "java.sql..", "javax.sql..", "org.hibernate..")
            .because("the rules of the product must be testable without a framework, a database or the web")
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule domainKnowsNoOtherLayer = noClasses()
            .that()
            .resideInAPackage("..evolution.domain..")
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage("..evolution.web..", "..evolution.application..", "..evolution.adapters..")
            .because("everything may depend on the domain, never the other way round")
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule applicationDoesNotKnowTheWeb = noClasses()
            .that()
            .resideInAPackage("..evolution.application..")
            .should()
            .dependOnClassesThat()
            .resideInAPackage("..evolution.web..")
            .because("a use case must not care who calls it")
            .allowEmptyShould(true);
}
