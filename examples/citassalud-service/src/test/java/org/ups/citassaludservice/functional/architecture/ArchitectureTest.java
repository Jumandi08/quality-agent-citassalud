package org.ups.citassaludservice.functional.architecture;

import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * @see <a href="specs/001-reserva-cita-online/spec.md">US-01</a>
 */
@AnalyzeClasses(packages = "org.ups.citassaludservice")
public class ArchitectureTest {

    @ArchTest
    static final ArchRule domain_must_not_depend_on_application =
        noClasses().that().resideInAPackage("..domain..")
            .should().dependOnClassesThat()
            .resideInAnyPackage("..application..", "..adapters..", "..infrastructure..");

    @ArchTest
    static final ArchRule application_must_not_depend_on_adapters =
        noClasses().that().resideInAPackage("..application..")
            .should().dependOnClassesThat()
            .resideInAnyPackage("..adapters..", "..infrastructure..");

    @ArchTest
    static final ArchRule domain_must_not_use_spring =
        noClasses().that().resideInAPackage("..domain..")
            .should().dependOnClassesThat()
            .resideInAPackage("org.springframework..");

    @ArchTest
    static final ArchRule application_must_not_use_spring_framework =
        noClasses().that().resideInAPackage("..application..")
            .should().dependOnClassesThat(
                com.tngtech.archunit.base.DescribedPredicate
                    .describe("reside in package 'org.springframework..' and not in 'org.springframework.dao..'",
                        clazz -> clazz.getPackageName().startsWith("org.springframework")
                            && !clazz.getPackageName().startsWith("org.springframework.dao")))
            .because("application layer must not import Spring annotations or JPA classes; " +
                "org.springframework.dao.. is allowed as a conscious exception because it is the " +
                "provider-agnostic exception hierarchy Spring Data uses for optimistic locking / " +
                "integrity violations, which application/usecase must catch to translate into " +
                "domain exceptions like FranjaNoDisponibleException");
}
