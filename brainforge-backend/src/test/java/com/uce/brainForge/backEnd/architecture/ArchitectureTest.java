package com.uce.brainForge.backEnd.architecture;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import com.tngtech.archunit.library.GeneralCodingRules;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import org.springframework.data.repository.Repository;
import org.springframework.web.bind.annotation.RestController;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noFields;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

@AnalyzeClasses(
        packages = "com.uce.brainForge.backEnd",
        importOptions = ImportOption.DoNotIncludeTests.class
)
class ArchitectureTest {

    private static final String[] BUSINESS_MODULES = {
            "..organization..",
            "..identity..",
            "..courses..",
            "..learning..",
            "..evaluations..",
            "..aimodels..",
            "..notifications..",
            "..monitoring..",
            "..analytics.."
    };

    // =========================================================================
    // 1. HEXAGONAL CORE ISOLATION (DOMAIN & APPLICATION)
    // =========================================================================

    @ArchTest
    static final ArchRule domain_must_be_pure_java =
            noClasses()
                    .that().resideInAPackage("..domain..")
                    .should().dependOnClassesThat().resideInAnyPackage(
                            "..application..",
                            "..infrastructure..",
                            "org.springframework..",
                            "jakarta.persistence..",
                            "jakarta.servlet..",
                            "jakarta.validation..",
                            "com.fasterxml.jackson..",
                            "tools.jackson.."
                    )
                    .because("Domain layer must be pure Java without framework or outer layer dependencies");

    @ArchTest
    static final ArchRule application_must_not_depend_on_infrastructure_or_web_or_jpa =
            noClasses()
                    .that().resideInAPackage("..application..")
                    .should().dependOnClassesThat().resideInAnyPackage(
                            "..infrastructure..",
                            "jakarta.persistence..",
                            "jakarta.servlet..",
                            "org.springframework.web..",
                            "org.springframework.data..",
                            "com.fasterxml.jackson..",
                            "tools.jackson.."
                    )
                    .because("Application layer orchestrates use cases via ports and never imports infrastructure, web, JPA, or Jackson");

    @ArchTest
    static final ArchRule domain_repositories_must_be_interfaces =
            classes()
                    .that().resideInAPackage("..domain.repository..")
                    .should().beInterfaces()
                    .because("Domain repositories are ports (contracts); implementations live in infrastructure");

    @ArchTest
    static final ArchRule application_ports_must_be_interfaces =
            classes()
                    .that().resideInAPackage("..application..port..")
                    .should().beInterfaces()
                    .because("Inbound and outbound ports must be defined as interfaces");

    @ArchTest
    static final ArchRule inbound_ports_must_declare_single_execute_method =
            classes()
                    .that().resideInAPackage("..application..port.in..")
                    .should().haveSimpleNameEndingWith("UseCase")
                    .andShould(declareSingleExecuteMethod())
                    .because("Every Clean Architecture inbound use case port must follow the 1 UseCase = 1 execute(...) convention");

    private static ArchCondition<JavaClass> declareSingleExecuteMethod() {
        return new ArchCondition<>("declare exactly one method named 'execute'") {
            @Override
            public void check(JavaClass item, ConditionEvents events) {
                var methods = item.getMethods();
                boolean valid = methods.size() == 1
                        && methods.stream().map(JavaMethod::getName).allMatch("execute"::equals);
                if (!valid) {
                    String found = methods.stream().map(JavaMethod::getName).sorted().toList().toString();
                    events.add(SimpleConditionEvent.violated(item,
                            item.getName() + " must declare exactly 1 method named 'execute', found: " + found));
                }
            }
        };
    }

    // =========================================================================
    // 2. CQRS SEPARATION (COMMAND vs QUERY, WRITE vs READ)
    // =========================================================================

    @ArchTest
    static final ArchRule query_side_must_not_depend_on_domain_models_or_write_repositories =
            noClasses()
                    .that().resideInAPackage("..application.query..")
                    .should().dependOnClassesThat().resideInAnyPackage(
                            "..domain.model..",
                            "..domain.repository..",
                            "..application.command.."
                    )
                    .because("Query side must use ReadPorts and view DTOs without loading domain aggregates or invoking commands");

    @ArchTest
    static final ArchRule command_side_must_not_depend_on_query_side =
            noClasses()
                    .that().resideInAPackage("..application.command..")
                    .should().dependOnClassesThat().resideInAPackage("..application.query..")
                    .because("Commands must operate on domain repositories and command ports, never query projections");

    @ArchTest
    static final ArchRule spring_data_repositories_must_reside_in_persistence_repository_package =
            classes()
                    .that().areAssignableTo(Repository.class)
                    .should().resideInAPackage("..infrastructure.out.persistence.repository..")
                    .andShould().haveSimpleNameEndingWith("JpaRepository")
                    .because("Each JPA entity has a single unified Spring Data repository in infrastructure.out.persistence.repository");

    // =========================================================================
    // 3. MODULAR BOUNDARIES & ACYCLICITY
    // =========================================================================

    @ArchTest
    static final ArchRule common_must_not_depend_on_business_modules =
            noClasses()
                    .that().resideInAPackage("..common..")
                    .should().dependOnClassesThat().resideInAnyPackage(BUSINESS_MODULES)
                    .because("common is strictly cross-cutting and must never depend on any business module");

    @ArchTest
    static final ArchRule modules_must_be_free_of_cycles =
            slices()
                    .matching("com.uce.brainForge.backEnd.(*)..")
                    .should().beFreeOfCycles()
                    .because("Top-level modules must form a strict DAG with zero circular dependencies");

    // =========================================================================
    // 4. INFRASTRUCTURE PLACEMENT, NAMING & ENTITY DECOUPLING
    // =========================================================================

    @ArchTest
    static final ArchRule controllers_must_reside_in_web_package_and_end_with_controller =
            classes()
                    .that().areAnnotatedWith(RestController.class)
                    .should().resideInAPackage("..infrastructure.in.web..")
                    .andShould().haveSimpleNameEndingWith("Controller")
                    .because("REST controllers are primary adapters living in infrastructure.in.web");

    @ArchTest
    static final ArchRule jpa_entities_must_reside_in_persistence_and_end_with_entity =
            classes()
                    .that().areAnnotatedWith(Entity.class)
                    .should().resideInAPackage("..infrastructure.out.persistence..")
                    .andShould().haveSimpleNameEndingWith("Entity")
                    .because("JPA entities belong exclusively to infrastructure.out.persistence");

    @ArchTest
    static final ArchRule jpa_entities_must_be_decoupled_with_scalar_foreign_keys =
            noFields()
                    .that().areDeclaredInClassesThat().areAnnotatedWith(Entity.class)
                    .should().beAnnotatedWith(ManyToOne.class)
                    .orShould().beAnnotatedWith(OneToOne.class)
                    .orShould().beAnnotatedWith(ManyToMany.class)
                    .orShould().beAnnotatedWith(OneToMany.class)
                    .orShould().beAnnotatedWith(JoinTable.class)
                    .orShould().beAnnotatedWith(MapsId.class)
                    .because("JPA entities must remain decoupled using scalar UUID foreign keys instead of tight object-graph associations");

    @ArchTest
    static final ArchRule spring_data_repositories_must_reside_in_persistence =
            classes()
                    .that().areAssignableTo(Repository.class)
                    .should().resideInAPackage("..infrastructure.out.persistence..")
                    .because("Spring Data repositories are persistence details inside infrastructure.out.persistence");

    // =========================================================================
    // 5. GENERAL CODING STANDARDS
    // =========================================================================

    @ArchTest
    static final ArchRule no_field_injection =
            GeneralCodingRules.NO_CLASSES_SHOULD_USE_FIELD_INJECTION
                    .because("Use constructor injection for immutability and testability");

    @ArchTest
    static final ArchRule no_standard_streams =
            GeneralCodingRules.NO_CLASSES_SHOULD_ACCESS_STANDARD_STREAMS
                    .because("Use SLF4J Logger instead of System.out or System.err");
}
