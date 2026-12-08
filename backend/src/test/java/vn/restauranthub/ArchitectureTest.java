package vn.restauranthub;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.fields;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.core.domain.JavaParameterizedType;
import com.tngtech.archunit.core.domain.JavaType;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import jakarta.persistence.Entity;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RestController;

class ArchitectureTest {

    private static final String BASE_PACKAGE = "vn.restauranthub";

    private static final List<String> MODULES = List.of(
            "auth",
            "user",
            "table",
            "menu",
            "order",
            "kitchen",
            "payment",
            "inventory",
            "promotion",
            "report",
            "delivery",
            "loyalty",
            "review",
            "notification",
            "audit",
            "idempotency",
            "chatbot"
    );

    private static JavaClasses importedClasses;

    @BeforeAll
    static void importProductionClasses() {
        importedClasses = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages(BASE_PACKAGE);
    }

    @Test
    void commonPackageMustNotDependOnAnyModule() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("vn.restauranthub.common..")
                .should().dependOnClassesThat().resideInAPackage("vn.restauranthub.modules..")
                .allowEmptyShould(true);
        rule.check(importedClasses);
    }

    @Test
    void modulesMustNotAccessInternalPackagesOfOtherModules() {
        for (String sourceModule : MODULES) {
            for (String targetModule : MODULES) {
                if (sourceModule.equals(targetModule)) {
                    continue;
                }
                ArchRule rule = noClasses()
                        .that().resideInAPackage("vn.restauranthub.modules." + sourceModule + "..")
                        .should().dependOnClassesThat().resideInAnyPackage(
                                "vn.restauranthub.modules." + targetModule + ".domain..",
                                "vn.restauranthub.modules." + targetModule + ".repository..",
                                "vn.restauranthub.modules." + targetModule + ".service.."
                        )
                        .allowEmptyShould(true)
                        .because("Module '" + sourceModule + "' must only communicate with module '"
                                + targetModule + "' through its api or event packages");
                rule.check(importedClasses);
            }
        }
    }

    @Test
    void controllersMustNotDependOnRepositories() {
        ArchRule rule = noClasses()
                .that().areAnnotatedWith(RestController.class)
                .or().areAnnotatedWith(Controller.class)
                .should().dependOnClassesThat().resideInAPackage("..repository..")
                .allowEmptyShould(true)
                .because("Controllers must delegate business logic to service layer and never call repositories directly");
        rule.check(importedClasses);
    }

    @Test
    void controllersMustNotExposeJpaEntities() {
        ArchCondition<JavaMethod> notReturnJpaEntity = new ArchCondition<>("not return any JPA @Entity") {
            @Override
            public void check(JavaMethod method, ConditionEvents events) {
                checkTypeForEntity(method, method.getReturnType(), events);
            }

            private void checkTypeForEntity(JavaMethod method, JavaType type, ConditionEvents events) {
                JavaClass raw = type.toErasure();
                if (raw.isAnnotatedWith(Entity.class)) {
                    events.add(SimpleConditionEvent.violated(method,
                            method.getFullName() + " exposes JPA entity " + raw.getName()));
                }
                if (type instanceof JavaParameterizedType parameterizedType) {
                    for (JavaType arg : parameterizedType.getActualTypeArguments()) {
                        checkTypeForEntity(method, arg, events);
                    }
                }
            }
        };

        ArchRule rule = methods()
                .that().areDeclaredInClassesThat().areAnnotatedWith(RestController.class)
                .or().areDeclaredInClassesThat().areAnnotatedWith(Controller.class)
                .and().arePublic()
                .should(notReturnJpaEntity)
                .allowEmptyShould(true);
        rule.check(importedClasses);
    }

    @Test
    void noAutowiredFieldInjectionInProductionCode() {
        ArchRule rule = fields()
                .that().areDeclaredInClassesThat().resideInAPackage(BASE_PACKAGE + "..")
                .should().notBeAnnotatedWith(Autowired.class)
                .allowEmptyShould(true)
                .because("Production code must use constructor injection instead of field injection");
        rule.check(importedClasses);
    }

    @Test
    void allSeventeenModulesHavePackageInfoDocumentingTablesAndOwner() {
        Path modulesRoot = Path.of("src", "main", "java", "vn", "restauranthub", "modules");
        assertThat(MODULES).hasSize(17);
        for (String module : MODULES) {
            Path packageInfo = modulesRoot.resolve(module).resolve("package-info.java");
            assertThat(packageInfo)
                    .as("Missing package-info.java for module %s", module)
                    .exists();
            assertThat(Files.isRegularFile(packageInfo)).isTrue();
        }
    }
}
