package dev.workshop.library.adapter.in.cli;

import static org.assertj.core.api.Assertions.assertThat;

import dev.workshop.library.adapter.out.memory.InMemoryLoanRepository;
import dev.workshop.library.adapter.out.memory.MemberDirectory;
import dev.workshop.library.adapter.out.memory.MemberDirectoryCategories;
import dev.workshop.library.application.service.LateFeeService;
import dev.workshop.library.application.service.LoanService;
import dev.workshop.library.application.service.Today;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LibraryCliTest {

  private final InMemoryLoanRepository loans = new InMemoryLoanRepository();
  private final LoanService service = new LoanService(loans);
  private LocalDate feeDay = LocalDate.of(2030, 3, 4);
  private final Clock clock =
      new Clock() {
        @Override
        public ZoneOffset getZone() {
          return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
          return this;
        }

        @Override
        public Instant instant() {
          return feeDay.atStartOfDay(ZoneOffset.UTC).toInstant();
        }
      };
  private final LibraryCli cli =
      new LibraryCli(
          service,
          service,
          service,
          new LateFeeService(loans, new MemberDirectoryCategories(), clock));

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
  void testFee() {
    assertThat(cli.handle("fee B1")).isEqualTo("Error: Book B1 is not on loan");

    cli.handle("borrow B1 alice");
    feeDay = LocalDate.of(2030, 3, 18);
    assertThat(cli.handle("fee B1")).isEqualTo("Late fee for book B1: 0.00 EUR");

    feeDay = LocalDate.of(2030, 3, 27);
    assertThat(cli.handle("fee B1")).isEqualTo("Late fee for book B1: 5.50 EUR");

    feeDay = LocalDate.of(2030, 6, 1);
    assertThat(cli.handle("fee B1")).isEqualTo("Late fee for book B1: 20.00 EUR");
  }

  @Test
  void testFeeStaff() {
    MemberDirectory.register("bob", "STAFF");
    cli.handle("borrow B1 bob");
    feeDay = LocalDate.of(2030, 6, 1);

    assertThat(cli.handle("fee B1")).isEqualTo("Late fee for book B1: 0.00 EUR");
  }

  @Test
  void testUsage() {
    assertThat(cli.handle("dance")).isEqualTo(LibraryCli.USAGE);
    assertThat(cli.handle("borrow B1")).isEqualTo(LibraryCli.USAGE);
    assertThat(cli.handle("return")).isEqualTo(LibraryCli.USAGE);
    assertThat(cli.handle("status")).isEqualTo(LibraryCli.USAGE);
    assertThat(cli.handle("fee")).isEqualTo(LibraryCli.USAGE);
    assertThat(cli.handle("fee B1 now")).isEqualTo(LibraryCli.USAGE);
    assertThat(cli.handle("return B1 now")).isEqualTo(LibraryCli.USAGE);
    assertThat(cli.handle("status B1 now")).isEqualTo(LibraryCli.USAGE);
    assertThat(cli.handle("borrow B1 alice now")).isEqualTo(LibraryCli.USAGE);
  }
}
