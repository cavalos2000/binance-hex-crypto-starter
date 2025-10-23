package dev.crypto.order.architecture;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.library.Architectures;
import com.tngtech.archunit.core.domain.JavaClasses;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static org.junit.jupiter.api.Assertions.assertFalse;

public class ArchitectureTest {

  private static final JavaClasses CLASSES = new ClassFileImporter()
      .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
      .importPackages("dev.crypto.order");

  @Test
  void domainShouldNotDependOnDtoOrInfra() {
    ArchRule rule = noClasses().that().resideInAPackage("..domain..")
        .should().dependOnClassesThat()
        .resideInAnyPackage("..application.dto..", "..infra..");
    rule.check(CLASSES);
  }

  @Test
  void dtoShouldRemainTransportOnly() {
    for (JavaClass dtoClass : CLASSES.that(resideInAPackage("..application.dto.."))) {
      boolean hasInvalidDependency = dtoClass.getDirectDependenciesFromSelf().stream()
          .map(dependency -> dependency.getTargetClass())
          .anyMatch(target -> target.getPackageName().contains(".domain") && !target.isEnum());
      assertFalse(hasInvalidDependency, "DTO " + dtoClass.getName()
          + " depends on non-enum domain type");
    }
  }

  @Test
  void adaptersShouldNotBypassApplicationLayer() {
    ArchRule rule = Architectures.layeredArchitecture()
        .consideringOnlyDependenciesInLayers()
        .layer("Adapters").definedBy("..infra..")
        .layer("Application").definedBy("..application..")
        .layer("Domain").definedBy("..domain..")
        .whereLayer("Domain").mayOnlyAccessLayers("Domain")
        .whereLayer("Application").mayOnlyAccessLayers("Domain", "Application")
        .whereLayer("Adapters").mayOnlyAccessLayers("Application", "Domain", "Adapters");
    rule.check(CLASSES);
  }
}
