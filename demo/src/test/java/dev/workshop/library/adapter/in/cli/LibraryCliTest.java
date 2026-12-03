package dev.workshop.library.adapter.in.cli;

import static org.assertj.core.api.Assertions.assertThat;

import dev.workshop.library.adapter.out.memory.InMemoryLoanRepository;
import dev.workshop.library.adapter.out.memory.InMemoryReservationRepository;
import dev.workshop.library.application.port.in.CancelReservationUseCase;
import dev.workshop.library.application.port.in.ListReservationsUseCase;
import dev.workshop.library.application.port.in.ReservationListing;
import dev.workshop.library.application.port.in.ReserveBookUseCase;
import dev.workshop.library.application.service.LoanService;
import dev.workshop.library.application.service.ReservationService;
import dev.workshop.library.application.service.Today;
import dev.workshop.library.domain.BookId;
import dev.workshop.library.domain.DuplicateReservationException;
import dev.workshop.library.domain.MemberId;
import dev.workshop.library.domain.NoReservationException;
import dev.workshop.library.domain.Reservation;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LibraryCliTest {

  private final InMemoryLoanRepository loans = new InMemoryLoanRepository();
  private final LoanService service =
      new LoanService(
          loans,
          new ReservationService(
              new InMemoryReservationRepository(),
              loans,
              Clock.fixed(Instant.parse("2030-03-04T00:00:00Z"), ZoneOffset.UTC)));
  private final List<Reservation> reserved = new ArrayList<>();
  private final Map<BookId, ReservationListing> queues =
      Map.of(
          new BookId("B7"),
          new ReservationListing(
              List.of(
                  reservation("B7", "bob"), reservation("B7", "carol"), reservation("B7", "dan")),
              Optional.empty()),
          new BookId("B8"),
          new ReservationListing(
              List.of(reservation("B8", "bob"), reservation("B8", "carol")),
              Optional.of(LocalDate.of(2026, 12, 8))));
  private final ReserveBookUseCase reserveStub =
      (book, member) -> {
        Reservation reservation = new Reservation(book, member, LocalDate.of(2030, 3, 4));
        reserved.add(reservation);
        return reservation;
      };
  private final ListReservationsUseCase listStub =
      book -> queues.getOrDefault(book, new ReservationListing(List.of(), Optional.empty()));
  private final List<Reservation> cancelled = new ArrayList<>();
  private final CancelReservationUseCase cancelStub =
      (book, member) -> cancelled.add(new Reservation(book, member, LocalDate.of(2030, 3, 4)));
  private final LibraryCli cli =
      new LibraryCli(service, service, service, reserveStub, listStub, cancelStub);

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
            listStub,
            cancelStub);

    assertThat(failing.handle("reserve B1 bob"))
        .isEqualTo("Error: Member bob has already reserved book B1");
  }

  @Test
  void reservationsListsTheQueueOfTheBookInOrderOneLineEach() {
    assertThat(cli.handle("reservations B7")).isEqualTo("1. bob\n2. carol\n3. dan");
  }

  @Test
  void reservationsShowTheLastDayOfTheHoldOnTheFirstLineOfAHeldBook() {
    assertThat(cli.handle("reservations B8")).isEqualTo("1. bob (held until 2026-12-08)\n2. carol");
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
                + " | reserve <book> <member> | reservations <book> | cancel <book> <member>");
    assertThat(cli.handle("reserve B1")).isEqualTo(LibraryCli.USAGE);
    assertThat(cli.handle("reserve B1 bob now")).isEqualTo(LibraryCli.USAGE);
    assertThat(cli.handle("reservations")).isEqualTo(LibraryCli.USAGE);
    assertThat(cli.handle("reservations B1 bob")).isEqualTo(LibraryCli.USAGE);
    assertThat(cli.handle("cancel B1")).isEqualTo(LibraryCli.USAGE);
    assertThat(cli.handle("cancel B1 bob now")).isEqualTo(LibraryCli.USAGE);
    assertThat(reserved).isEmpty();
    assertThat(cancelled).isEmpty();
  }

  @Test
  void cancelConfirmsTheCancelOfTheReservationOfTheBookForTheMember() {
    assertThat(cli.handle(" cancel  B1  bob "))
        .isEqualTo("Reservation of book B1 for bob cancelled");
    assertThat(cancelled).containsExactly(reservation("B1", "bob"));
  }

  @Test
  void aCancelWithoutAReservationIsShownAsAnError() {
    LibraryCli failing =
        new LibraryCli(
            service,
            service,
            service,
            reserveStub,
            listStub,
            (book, member) -> {
              throw new NoReservationException(book, member);
            });

    assertThat(failing.handle("cancel B1 bob"))
        .isEqualTo("Error: Member bob has no reservation for book B1");
  }

  @Test
  void reservationsShowTheNextHolderAfterAnUnclaimedHoldExpires() {
    InMemoryReservationRepository reservations = new InMemoryReservationRepository();
    on(LocalDate.of(2030, 3, 4), reservations).handle("borrow B1 alice");
    on(LocalDate.of(2030, 3, 4), reservations).handle("reserve B1 bob");
    on(LocalDate.of(2030, 3, 4), reservations).handle("reserve B1 carol");
    on(LocalDate.of(2030, 3, 8), reservations).handle("return B1");

    assertThat(on(LocalDate.of(2030, 3, 12), reservations).handle("reservations B1"))
        .isEqualTo("1. bob (held until 2030-03-12)\n2. carol");
    assertThat(on(LocalDate.of(2030, 3, 13), reservations).handle("reservations B1"))
        .isEqualTo("1. carol (held until 2030-03-15)");
  }

  /** A CLI wired to real services that read this day from their clock. */
  private LibraryCli on(LocalDate day, InMemoryReservationRepository reservations) {
    Today.fix(day);
    ReservationService reservationService =
        new ReservationService(
            reservations,
            loans,
            Clock.fixed(day.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC));
    LoanService loanService = new LoanService(loans, reservationService);
    return new LibraryCli(
        loanService,
        loanService,
        loanService,
        reservationService,
        reservationService,
        reservationService);
  }

  private static Reservation reservation(String book, String member) {
    return new Reservation(new BookId(book), new MemberId(member), LocalDate.of(2030, 3, 4));
  }
}
