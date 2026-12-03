package dev.workshop.library.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.workshop.library.adapter.out.memory.InMemoryLoanRepository;
import dev.workshop.library.adapter.out.memory.InMemoryReservationRepository;
import dev.workshop.library.adapter.out.memory.MemberDirectory;
import dev.workshop.library.application.port.in.BorrowBookUseCase;
import dev.workshop.library.application.port.in.ListReservationsUseCase;
import dev.workshop.library.application.port.in.ReserveBookUseCase;
import dev.workshop.library.domain.BookAvailableException;
import dev.workshop.library.domain.BookId;
import dev.workshop.library.domain.DuplicateReservationException;
import dev.workshop.library.domain.Loan;
import dev.workshop.library.domain.MemberId;
import dev.workshop.library.domain.OwnLoanReservationException;
import dev.workshop.library.domain.Reservation;
import dev.workshop.library.domain.ReservationLimitException;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ReservationServiceTest {

  private static final LocalDate TODAY = LocalDate.of(2030, 3, 4);
  private static final BookId BOOK = new BookId("B1");
  private static final MemberId ALICE = new MemberId("alice");
  private static final MemberId BOB = new MemberId("bob");
  private static final MemberId CAROL = new MemberId("carol");
  private static final BookId B2 = new BookId("B2");
  private static final BookId B3 = new BookId("B3");
  private static final BookId B4 = new BookId("B4");

  private final InMemoryLoanRepository loans = new InMemoryLoanRepository();
  private final LoanService loanService = new LoanService(loans);
  private final BorrowBookUseCase borrow = loanService;
  private final ReservationService reservationService =
      new ReservationService(
          new InMemoryReservationRepository(),
          loans,
          Clock.fixed(TODAY.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC));
  private final ReserveBookUseCase reserve = reservationService;
  private final ListReservationsUseCase list = reservationService;

  @BeforeEach
  void setUp() {
    Today.fix(TODAY);
  }

  @AfterEach
  void tearDown() {
    Today.reset();
    MemberDirectory.clear();
  }

  @Test
  void aMemberCanReserveABookThatAnotherMemberHasOnLoan() {
    borrow.borrow(BOOK, ALICE);

    Reservation reservation = reserve.reserve(BOOK, BOB);

    assertThat(reservation).isEqualTo(new Reservation(BOOK, BOB, TODAY));
    assertThat(list.reservations(BOOK)).containsExactly(new Reservation(BOOK, BOB, TODAY));
  }

  @Test
  void reservationsOfABookKeepTheOrderInWhichTheyWereMade() {
    borrow.borrow(BOOK, ALICE);

    reserve.reserve(BOOK, CAROL);
    reserve.reserve(BOOK, BOB);

    assertThat(list.reservations(BOOK))
        .extracting(Reservation::memberId)
        .containsExactly(CAROL, BOB);
  }

  @Test
  void aBookWithNoOpenLoanCannotBeReserved() {
    assertThatThrownBy(() -> reserve.reserve(BOOK, BOB))
        .isInstanceOf(BookAvailableException.class)
        .hasMessage("Book B1 is available: borrow it instead");
    assertThat(list.reservations(BOOK)).isEmpty();
  }

  @Test
  void aReturnedBookCannotBeReserved() {
    borrow.borrow(BOOK, ALICE);
    loanService.returnBook(BOOK);

    assertThatThrownBy(() -> reserve.reserve(BOOK, BOB)).isInstanceOf(BookAvailableException.class);
  }

  @Test
  void theMemberWhoHasTheBookOnLoanCannotReserveIt() {
    borrow.borrow(BOOK, ALICE);

    assertThatThrownBy(() -> reserve.reserve(BOOK, ALICE))
        .isInstanceOf(OwnLoanReservationException.class)
        .hasMessage("Member alice has book B1 on loan and cannot reserve it");
    assertThat(list.reservations(BOOK)).isEmpty();
  }

  @Test
  void aMemberCannotReserveTheSameBookTwice() {
    borrow.borrow(BOOK, ALICE);
    reserve.reserve(BOOK, BOB);
    reserve.reserve(BOOK, CAROL);

    assertThatThrownBy(() -> reserve.reserve(BOOK, BOB))
        .isInstanceOf(DuplicateReservationException.class)
        .hasMessage("Member bob has already reserved book B1");
    assertThat(list.reservations(BOOK))
        .extracting(Reservation::memberId)
        .containsExactly(BOB, CAROL);
  }

  @Test
  void aMemberCanHoldThreeActiveReservations() {
    borrowAll(BOOK, B2, B3);
    reserve.reserve(BOOK, BOB);
    reserve.reserve(B2, BOB);

    reserve.reserve(B3, BOB);

    assertThat(list.reservations(B3)).extracting(Reservation::memberId).containsExactly(BOB);
  }

  @Test
  void aFourthActiveReservationIsRejected() {
    borrowAll(BOOK, B2, B3, B4);
    reserve.reserve(BOOK, BOB);
    reserve.reserve(B2, BOB);
    reserve.reserve(B3, BOB);

    assertThatThrownBy(() -> reserve.reserve(B4, BOB))
        .isInstanceOf(ReservationLimitException.class)
        .hasMessage("Member bob already has 3 active reservations");
    assertThat(list.reservations(B4)).isEmpty();
  }

  @Test
  void theReservationsOfOtherMembersDoNotCountTowardTheLimit() {
    borrowAll(BOOK, B2, B3, B4);
    reserve.reserve(BOOK, CAROL);
    reserve.reserve(B2, CAROL);
    reserve.reserve(B3, CAROL);

    reserve.reserve(B4, BOB);

    assertThat(list.reservations(B4)).extracting(Reservation::memberId).containsExactly(BOB);
  }

  private void borrowAll(BookId... books) {
    for (BookId book : books) {
      borrow.borrow(book, ALICE);
    }
  }

  @Test
  void aStaffMemberGetsNoPriorityInTheQueue() {
    MemberDirectory.register(CAROL.value(), "STAFF");
    borrow.borrow(BOOK, ALICE);

    reserve.reserve(BOOK, BOB);
    reserve.reserve(BOOK, CAROL);

    assertThat(list.reservations(BOOK))
        .extracting(Reservation::memberId)
        .containsExactly(BOB, CAROL);
  }

  @Test
  void aReservationLeavesTheCurrentLoanUnchanged() {
    Loan loan = borrow.borrow(BOOK, ALICE);

    reserve.reserve(BOOK, BOB);

    assertThat(loanService.findOpenLoan(BOOK)).containsSame(loan);
    assertThat(loan.getMemberId()).isEqualTo(ALICE);
    assertThat(loan.getDueDate()).isEqualTo(LocalDate.of(2030, 3, 18));
  }
}
