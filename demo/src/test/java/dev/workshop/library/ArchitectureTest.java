package dev.workshop.library;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noFields;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noMethods;
import static com.tngtech.archunit.library.freeze.FreezingArchRule.freeze;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import java.math.BigDecimal;

/**
 * The target architecture and the conventions for new code, as executable rules.
 *
 * <p>A rule inside {@code freeze(...)} has known violations in legacy code. They are recorded in
 * src/test/resources/frozen-violations. Old violations pass. A new violation fails.
 */
@AnalyzeClasses(
    packages = "dev.workshop.library",
    importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

  private static final String TODAY = "dev.workshop.library.application.service.Today";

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
      freeze(
          noClasses()
              .that()
              .resideInAPackage("..application..")
              .should()
              .dependOnClassesThat()
              .resideInAPackage("..adapter..")
              .because(
                  "use cases talk to the outside world only through ports."
                      + " Fix: add a port in application.port.out and implement it in an adapter"));

  @ArchTest
  static final ArchRule INBOUND_ADAPTERS_CALL_USE_CASES_ONLY =
      freeze(
          noClasses()
              .that()
              .resideInAPackage("..adapter.in..")
              .should()
              .dependOnClassesThat()
              .resideInAnyPackage("..adapter.out..", "..application.service..")
              .because(
                  "an inbound adapter calls a use case interface in application.port.in."
                      + " Fix: add the operation to a use case interface. Only Main wires adapters"));

  @ArchTest
  static final ArchRule OUTBOUND_ADAPTERS_IMPLEMENT_PORTS_ONLY =
      noClasses()
          .that()
          .resideInAPackage("..adapter.out..")
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage(
              "..adapter.in..", "..application.service..", "..application.port.in..")
          .because("an outbound adapter only implements a port in application.port.out");

  @ArchTest
  static final ArchRule NO_NEW_USE_OF_THE_GLOBAL_CLOCK =
      freeze(
          noClasses()
              .that()
              .doNotHaveFullyQualifiedName(TODAY)
              .should()
              .dependOnClassesThat()
              .haveFullyQualifiedName(TODAY)
              .because(
                  "Today is a global, mutable clock."
                      + " Fix: a domain function takes LocalDate today as a parameter,"
                      + " a service gets the date from an injected java.time.Clock"));

  @ArchTest
  static final ArchRule NO_NEW_SETTERS_IN_THE_DOMAIN =
      freeze(
          noMethods()
              .that()
              .areDeclaredInClassesThat()
              .resideInAPackage("..domain..")
              .should()
              .haveNameMatching("set[A-Z].*")
              .because(
                  "new domain types are immutable."
                      + " Fix: use a record, and return a new value in place of a change"));

  @ArchTest
  static final ArchRule MONEY_IS_A_NUMBER_OF_CENTS_IN_RESULTS =
      noMethods()
          .that()
          .areDeclaredInClassesThat()
          .resideInAnyPackage("..domain..", "..application..")
          .should()
          .haveRawReturnType(double.class)
          .orShould()
          .haveRawReturnType(float.class)
          .orShould()
          .haveRawReturnType(BigDecimal.class)
          .because("an amount of money is a long number of euro cents. Fix: use long cents");

  @ArchTest
  static final ArchRule MONEY_IS_A_NUMBER_OF_CENTS_IN_FIELDS =
      noFields()
          .that()
          .areDeclaredInClassesThat()
          .resideInAnyPackage("..domain..", "..application..")
          .should()
          .haveRawType(double.class)
          .orShould()
          .haveRawType(float.class)
          .orShould()
          .haveRawType(BigDecimal.class)
          .because("an amount of money is a long number of euro cents. Fix: use long cents");
}
