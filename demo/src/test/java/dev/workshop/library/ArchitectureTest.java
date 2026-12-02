package dev.workshop.library;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/**
 * The hexagonal architecture as executable rules. Dependencies point inward: adapter -> application
 * -> domain.
 */
@AnalyzeClasses(
    packages = "dev.workshop.library",
    importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

  @ArchTest
  static final ArchRule DOMAIN_IS_PURE =
      classes()
          .that()
          .resideInAPackage("..domain..")
          .should()
          .onlyDependOnClassesThat()
          .resideInAnyPackage("..domain..", "java..")
          .because(
              "the domain holds the business rules and must not know use cases, ports or adapters."
                  + " Fix: move the rule into a domain class, or pass the data in as a parameter");

  @ArchTest
  static final ArchRule APPLICATION_DOES_NOT_KNOW_ADAPTERS =
      noClasses()
          .that()
          .resideInAPackage("..application..")
          .should()
          .dependOnClassesThat()
          .resideInAPackage("..adapter..")
          .because(
              "use cases talk to the outside world only through ports."
                  + " Fix: add a method to a port in application.port.out and implement it in the"
                  + " adapter");

  @ArchTest
  static final ArchRule INBOUND_ADAPTERS_DO_NOT_KNOW_OUTBOUND_ADAPTERS =
      noClasses()
          .that()
          .resideInAPackage("..adapter.in..")
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage("..adapter.out..", "..application.service..")
          .because(
              "an inbound adapter calls a use case interface in application.port.in."
                  + " Fix: add the operation to a use case interface. Only Main wires adapters");

  @ArchTest
  static final ArchRule OUTBOUND_ADAPTERS_DO_NOT_KNOW_INBOUND_ADAPTERS =
      noClasses()
          .that()
          .resideInAPackage("..adapter.out..")
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage(
              "..adapter.in..", "..application.service..", "..application.port.in..")
          .because("an outbound adapter only implements a port in application.port.out");
}
