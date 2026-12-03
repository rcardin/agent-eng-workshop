package dev.workshop.library.adapter.in.cli;

import static org.assertj.core.api.Assertions.assertThat;

import dev.workshop.library.adapter.out.memory.InMemoryLoanRepository;
import dev.workshop.library.application.port.in.ListReservationsUseCase;
import dev.workshop.library.application.port.in.ReserveBookUseCase;
import dev.workshop.library.application.service.LoanService;
import dev.workshop.library.application.service.Today;
import dev.workshop.library.domain.BookId;
import dev.workshop.library.domain.DuplicateReservationException;
import dev.workshop.library.domain.MemberId;
import dev.workshop.library.domain.Reservation;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LibraryCliTest {

  private final LoanService service = new LoanService(new InMemoryLoanRepository());
  private final List<Reservation> reserved = new ArrayList<>();
  private final Map<BookId, List<Reservation>> queues =
      Map.of(
          new BookId("B7"),
          List.of(reservation("B7", "bob"), reservation("B7", "carol"), reservation("B7", "dan")));
  private final ReserveBookUseCase reserveStub =
      (book, member) -> {
        Reservation reservation = new Reservation(book, member, LocalDate.of(2030, 3, 4));
        reserved.add(reservation);
        return reservation;
      };
  private final ListReservationsUseCase listStub = book -> queues.getOrDefault(book, List.of());
  private final LibraryCli cli = new LibraryCli(service, service, service, reserveStub, listStub);

  @BeforeEach
  void setUp() {
    Today.fix(LocalDate.of(2030, 3, 4));
  }

  @AfterEach
  void tearDown() {
    Today.reset();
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
  void testUsage() {
    assertThat(cli.handle("dance")).isEqualTo(LibraryCli.USAGE);
    assertThat(cli.handle("borrow B1")).isEqualTo(LibraryCli.USAGE);
    assertThat(cli.handle("return")).isEqualTo(LibraryCli.USAGE);
    assertThat(cli.handle("status")).isEqualTo(LibraryCli.USAGE);
    assertThat(cli.handle("return B1 now")).isEqualTo(LibraryCli.USAGE);
    assertThat(cli.handle("status B1 now")).isEqualTo(LibraryCli.USAGE);
    assertThat(cli.handle("borrow B1 alice now")).isEqualTo(LibraryCli.USAGE);
  }

  @Test
  void reserveConfirmsTheReservationOfTheBookForTheMember() {
    assertThat(cli.handle(" reserve  B1  bob ")).isEqualTo("Book B1 reserved for bob");
    assertThat(reserved).containsExactly(reservation("B1", "bob"));
  }

  @Test
  void aRuleViolationOfAReservationIsShownAsAnError() {
    LibraryCli failing =
        new LibraryCli(
            service,
            service,
            service,
            (book, member) -> {
              throw new DuplicateReservationException(book, member);
            },
            listStub);

    assertThat(failing.handle("reserve B1 bob"))
        .isEqualTo("Error: Member bob has already reserved book B1");
  }

  @Test
  void reservationsListsTheQueueOfTheBookInOrderOneLineEach() {
    assertThat(cli.handle("reservations B7")).isEqualTo("1. bob\n2. carol\n3. dan");
  }

  @Test
  void reservationsOfABookThatNobodyReservedSaysSo() {
    assertThat(cli.handle("reservations B1")).isEqualTo("No reservations for book B1");
  }

  @Test
  void theUsageListsTheReservationCommands() {
    assertThat(LibraryCli.USAGE)
        .isEqualTo(
            "Usage: borrow <book> <member> | return <book> | status <book>"
                + " | reserve <book> <member> | reservations <book>");
    assertThat(cli.handle("reserve B1")).isEqualTo(LibraryCli.USAGE);
    assertThat(cli.handle("reserve B1 bob now")).isEqualTo(LibraryCli.USAGE);
    assertThat(cli.handle("reservations")).isEqualTo(LibraryCli.USAGE);
    assertThat(cli.handle("reservations B1 bob")).isEqualTo(LibraryCli.USAGE);
    assertThat(reserved).isEmpty();
  }

  private static Reservation reservation(String book, String member) {
    return new Reservation(new BookId(book), new MemberId(member), LocalDate.of(2030, 3, 4));
  }
}
