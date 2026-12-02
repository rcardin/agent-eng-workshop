package dev.workshop.library.adapter.in.cli;

import static org.assertj.core.api.Assertions.assertThat;

import dev.workshop.library.adapter.out.memory.InMemoryLoanRepository;
import dev.workshop.library.application.service.LoanService;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class LibraryCliTest {

  private final LoanService service =
      new LoanService(
          new InMemoryLoanRepository(),
          Clock.fixed(Instant.parse("2026-12-01T10:00:00Z"), ZoneOffset.UTC));
  private final LibraryCli cli = new LibraryCli(service, service);

  @Test
  void borrowPrintsTheDueDate() {
    assertThat(cli.handle("borrow B1 alice")).isEqualTo("Book B1 is due on 2026-12-15");
  }

  @Test
  void returnConfirmsTheBook() {
    cli.handle("borrow B1 alice");

    assertThat(cli.handle("  return   B1 ")).isEqualTo("Book B1 returned");
  }

  @Test
  void aRuleViolationIsReportedAsAnError() {
    assertThat(cli.handle("return B1")).isEqualTo("Error: Book B1 is not on loan");
  }

  @Test
  void anUnknownOrIncompleteCommandPrintsTheUsage() {
    assertThat(cli.handle("dance")).isEqualTo(LibraryCli.USAGE);
    assertThat(cli.handle("borrow B1")).isEqualTo(LibraryCli.USAGE);
    assertThat(cli.handle("return")).isEqualTo(LibraryCli.USAGE);
  }
}
