package com.dominikdorn.javavienna.portal.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.lang.ArchRule;

@AnalyzeClasses(
    packages = "com.dominikdorn.javavienna.portal",
    importOptions = {ImportOption.DoNotIncludeTests.class})
class HexagonalArchitectureTest {

  // Package constants
  private static final String BASE_PACKAGE = "com.dominikdorn.javavienna.portal";

  private static final String DOMAIN_PACKAGE = BASE_PACKAGE + ".domain..";
  private static final String DOMAIN_MODEL_PACKAGE = BASE_PACKAGE + ".domain.model..";

  private static final String APPLICATION_PACKAGE = BASE_PACKAGE + ".application..";
  private static final String PORT_IN_PACKAGE = BASE_PACKAGE + ".port.in..";
  private static final String PORT_OUT_PACKAGE = BASE_PACKAGE + ".port.out..";
  private static final String APPLICATION_SERVICE_PACKAGE = BASE_PACKAGE + ".application.service..";

  private static final String ADAPTER_IN_VAADIN_PACKAGE = BASE_PACKAGE + ".adapter.in.views..";
  private static final String ADAPTER_OUT_PERSISTENCE_PACKAGE =
      BASE_PACKAGE + ".adapter.out.persistence..";
  private static final String ADAPTER_OUT_API_PACKAGE = BASE_PACKAGE + ".adapter.out.api..";

  private static final String COMMON_PACKAGE = BASE_PACKAGE + ".common..";

  @Test
  @DisplayName("Domain Ports Should Be Interfaces")
  void domainPortsShouldBeInterfaces() {
    JavaClasses importedClasses =
        new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages(BASE_PACKAGE);

    ArchRule rule =
        classes()
            .that()
            .resideInAnyPackage(PORT_IN_PACKAGE, PORT_OUT_PACKAGE)
            .and()
            .areNotRecords()
            .should()
            .beInterfaces();

    rule.check(importedClasses);
  }

  @Test
  @DisplayName("Domain Models with 'Record' Suffix Should Be Records")
  void domainModelsWithRecordSuffixShouldBeRecords() {
    JavaClasses importedClasses =
        new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages(BASE_PACKAGE);

    ArchRule rule =
        classes()
            .that()
            .resideInAPackage(DOMAIN_MODEL_PACKAGE)
            .and()
            .haveSimpleNameEndingWith("Record")
            .should()
            .beRecords();

    rule.check(importedClasses);
  }

  @Test
  @DisplayName("Domain Models Should Not Depend On Spring or JPA")
  void domainModelsShouldNotDependOnFrameworks() {
    JavaClasses importedClasses =
        new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages(BASE_PACKAGE);

    ArchRule rule =
        noClasses()
            .that()
            .resideInAPackage(DOMAIN_MODEL_PACKAGE)
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage(
                "org.springframework..", "javax.persistence..", "jakarta.persistence..");

    rule.check(importedClasses);
  }

  @Test
  @DisplayName("Application Services Should Only Use Domain, Ports, and Spring Framework")
  void applicationServicesShouldUseDomainPortsAndSpring() {
    JavaClasses importedClasses =
        new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages(BASE_PACKAGE);

    ArchRule rule =
        classes()
            .that()
            .resideInAPackage(APPLICATION_SERVICE_PACKAGE)
            .should()
            .onlyDependOnClassesThat()
            .resideInAnyPackage(
                APPLICATION_SERVICE_PACKAGE,
                PORT_IN_PACKAGE,
                PORT_OUT_PACKAGE,
                DOMAIN_PACKAGE,
                COMMON_PACKAGE,
                "org.springframework..",
                "lombok..",
                "java..",
                "javax..",
                "jakarta..",
                "org.slf4j..",
                "" // Allow primitive types
                );

    rule.check(importedClasses);
  }

  @Test
  @DisplayName("Only Service Implementations Should Be Annotated with @Service")
  void onlyServiceImplementationsShouldBeAnnotatedWithService() {
    JavaClasses importedClasses =
        new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages(BASE_PACKAGE);

    ArchRule rule =
        classes()
            .that()
            .areAnnotatedWith(org.springframework.stereotype.Service.class)
            .should()
            .resideInAnyPackage(
                APPLICATION_SERVICE_PACKAGE,
                BASE_PACKAGE + ".security.service..",
                BASE_PACKAGE + ".usecase..impl" // Allow use case implementations
                );

    rule.check(importedClasses);
  }

  @Test
  @DisplayName("UI Should Not Depend On Persistence or External APIs")
  void uiShouldNotDependOnPersistenceOrExternalApis() {
    JavaClasses importedClasses =
        new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages(BASE_PACKAGE);

    ArchRule rule =
        noClasses()
            .that()
            .resideInAPackage(ADAPTER_IN_VAADIN_PACKAGE)
            .and()
            .haveSimpleNameNotContaining("Sample") // Exclude sample views
            .and()
            .haveSimpleNameNotContaining(
                "MainLayout") // Exclude MainLayout which needs security access
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage(
                ADAPTER_OUT_PERSISTENCE_PACKAGE,
                ADAPTER_OUT_API_PACKAGE,
                BASE_PACKAGE + ".adapter.out.meetupclient..");

    rule.check(importedClasses);
  }

  @Test
  @DisplayName("Persistence Layer Should Only Be Accessed From Application Or Adapters")
  void persistenceLayerShouldOnlyBeAccessedFromApplicationOrAdapters() {
    JavaClasses importedClasses =
        new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages(BASE_PACKAGE);

    ArchRule rule =
        noClasses()
            .that()
            .resideOutsideOfPackages(APPLICATION_PACKAGE, ADAPTER_OUT_PERSISTENCE_PACKAGE)
            .should()
            .accessClassesThat()
            .resideInAnyPackage(ADAPTER_OUT_PERSISTENCE_PACKAGE);

    rule.check(importedClasses);
  }

  @Test
  @DisplayName("Incoming Ports Should Not Depend On Outgoing Ports")
  void incomingPortsShouldNotDependOnOutgoingPorts() {
    JavaClasses importedClasses =
        new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages(BASE_PACKAGE);

    ArchRule rule =
        noClasses()
            .that()
            .resideInAPackage(PORT_IN_PACKAGE)
            .should()
            .dependOnClassesThat()
            .resideInAPackage(PORT_OUT_PACKAGE);

    rule.check(importedClasses);
  }

  @Test
  @DisplayName("UI Should Only Use Incoming Ports and Domain Models")
  void uiShouldOnlyUseIncomingPortsAndDomainModels() {
    JavaClasses importedClasses =
        new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages(BASE_PACKAGE);

    ArchRule rule =
        classes()
            .that()
            .resideInAPackage(ADAPTER_IN_VAADIN_PACKAGE)
            .and()
            .haveSimpleNameNotContaining("Sample")
            .and()
            .haveSimpleNameNotContaining("MainLayout")
            .and()
            .resideOutsideOfPackage("..debug..") // Exclude debug views from architecture rules
            .should()
            .onlyDependOnClassesThat()
            .resideInAnyPackage(
                ADAPTER_IN_VAADIN_PACKAGE,
                PORT_IN_PACKAGE,
                DOMAIN_PACKAGE,
                BASE_PACKAGE + ".usecase..", // Allow use cases
                "com.vaadin..",
                "org.vaadin..",
                "org.springframework.context..",
                "org.springframework.beans..",
                "org.springframework.stereotype..",
                "org.springframework.security..", // Allow Spring Security
                "org.springframework.data.domain..", // For Page interface
                BASE_PACKAGE + ".security..", // Allow security annotations and data
                "java..",
                "javax..",
                "jakarta..", // For Jakarta annotations
                "elemental..", // For Vaadin's elemental JSON
                "tools.jackson..", // For Jackson 3.x JSON handling in Vaadin components
                "lombok..",
                "org.slf4j..",
                "" // Allow primitive types
                );

    rule.check(importedClasses);
  }
}
