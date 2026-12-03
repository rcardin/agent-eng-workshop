package dev.workshop.library.adapter.in.cli;

import static org.assertj.core.api.Assertions.assertThat;

import dev.workshop.library.adapter.out.memory.InMemoryLoanRepository;
import dev.workshop.library.adapter.out.memory.MemberDirectory;
import dev.workshop.library.adapter.out.memory.MemberDirectoryCategories;
import dev.workshop.library.application.service.LateFeeService;
import dev.workshop.library.application.service.LoanService;
import dev.workshop.library.application.service.Today;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LibraryCliTest {

  private final InMemoryLoanRepository loans = new InMemoryLoanRepository();
  private final LoanService service = new LoanService(loans);
  private final LibraryCli cli = cliOn(LocalDate.of(2030, 3, 4));

  private LibraryCli cliOn(LocalDate today) {
    Clock clock = Clock.fixed(today.atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
    LateFeeService lateFees = new LateFeeService(loans, new MemberDirectoryCategories(), clock);
    return new LibraryCli(service, service, service, lateFees);
  }

  @BeforeEach
  void setUp() {
    Today.fix(LocalDate.of(2030, 3, 4));
  }

  @AfterEach
  void tearDown() {
    Today.reset();
    MemberDirectory.clear();
  }

  @Test
  void testBorrowAndReturn() {
    assertThat(cli.handle("borrow B1 alice")).isEqualTo("Book B1 is due on 2030-03-18");
    assertThat(cli.handle("  return   B1 ")).isEqualTo("Book B1 returned");
    assertThat(cli.handle("return B1")).isEqualTo("Error: Book B1 is not on loan");
  }

  @Test
  void testStatus() {
    assertThat(cli.handle("status B1")).isEqualTo("Book B1 is available");

    cli.handle("borrow B1 alice");
    assertThat(cli.handle("status B1")).isEqualTo("Book B1 is due on 2030-03-18");

    Today.fix(LocalDate.of(2030, 3, 18));
    assertThat(cli.handle("status B1")).isEqualTo("Book B1 is due on 2030-03-18");

    Today.fix(LocalDate.of(2030, 3, 21));
    assertThat(cli.handle("status B1")).isEqualTo("Book B1 is OVERDUE by 3 days");
  }

  @Test
  void feePrintsTheLateFeeThatTheMemberOwesToday() {
    cli.handle("borrow B1 alice");

    assertThat(cliOn(LocalDate.of(2030, 3, 18)).handle("fee B1"))
        .isEqualTo("Book B1 late fee: 0.00 EUR");
    // Tue 19 to Tue 26 without Sunday 24: 7 late days.
    assertThat(cliOn(LocalDate.of(2030, 3, 26)).handle("fee B1"))
        .isEqualTo("Book B1 late fee: 3.50 EUR");
  }

  @Test
  void feeIsZeroForAStaffMember() {
    MemberDirectory.register("bob", "STAFF");
    cli.handle("borrow B1 bob");

    assertThat(cliOn(LocalDate.of(2030, 5, 1)).handle("fee B1"))
        .isEqualTo("Book B1 late fee: 0.00 EUR");
  }

  @Test
  void feeForABookThatIsNotOnLoanIsAnError() {
    assertThat(cli.handle("fee B1")).isEqualTo("Error: Book B1 is not on loan");
  }

  @Test
  void testUsage() {
    assertThat(cli.handle("dance")).isEqualTo(LibraryCli.USAGE);
    assertThat(cli.handle("borrow B1")).isEqualTo(LibraryCli.USAGE);
    assertThat(cli.handle("return")).isEqualTo(LibraryCli.USAGE);
    assertThat(cli.handle("status")).isEqualTo(LibraryCli.USAGE);
    assertThat(cli.handle("return B1 now")).isEqualTo(LibraryCli.USAGE);
    assertThat(cli.handle("status B1 now")).isEqualTo(LibraryCli.USAGE);
    assertThat(cli.handle("borrow B1 alice now")).isEqualTo(LibraryCli.USAGE);
    assertThat(cli.handle("fee")).isEqualTo(LibraryCli.USAGE);
    assertThat(cli.handle("fee B1 now")).isEqualTo(LibraryCli.USAGE);
  }
}
