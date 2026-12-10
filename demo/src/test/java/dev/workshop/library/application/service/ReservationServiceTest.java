package dev.workshop.library.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.workshop.library.adapter.out.memory.InMemoryLoanRepository;
import dev.workshop.library.adapter.out.memory.InMemoryReservationRepository;
import dev.workshop.library.adapter.out.memory.MemberDirectory;
import dev.workshop.library.application.port.in.BorrowBookUseCase;
import dev.workshop.library.application.port.in.CancelReservationUseCase;
import dev.workshop.library.application.port.in.FindLoanUseCase;
import dev.workshop.library.application.port.in.ListReservationsUseCase;
import dev.workshop.library.application.port.in.ReservationListing;
import dev.workshop.library.application.port.in.ReserveBookUseCase;
import dev.workshop.library.application.port.in.ReturnBookUseCase;
import dev.workshop.library.domain.BookAvailableException;
import dev.workshop.library.domain.BookId;
import dev.workshop.library.domain.BookReservedException;
import dev.workshop.library.domain.DuplicateReservationException;
import dev.workshop.library.domain.Loan;
import dev.workshop.library.domain.MemberId;
import dev.workshop.library.domain.NoReservationException;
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
  private static final LocalDate FRIDAY = LocalDate.of(2030, 3, 8);
  private static final LocalDate SATURDAY = LocalDate.of(2030, 3, 9);
  private static final BookId BOOK = new BookId("B1");
  private static final MemberId ALICE = new MemberId("alice");
  private static final MemberId BOB = new MemberId("bob");
  private static final MemberId CAROL = new MemberId("carol");
  private static final MemberId DAN = new MemberId("dan");
  private static final BookId B2 = new BookId("B2");
  private static final BookId B3 = new BookId("B3");
  private static final BookId B4 = new BookId("B4");

  private final InMemoryLoanRepository loans = new InMemoryLoanRepository();
  private final InMemoryReservationRepository reservationRepository =
      new InMemoryReservationRepository();
  private BorrowBookUseCase borrow;
  private ReturnBookUseCase giveBack;
  private FindLoanUseCase findLoan;
  private ReserveBookUseCase reserve;
  private ListReservationsUseCase list;
  private CancelReservationUseCase cancel;

  @BeforeEach
  void setUp() {
    on(TODAY);
  }

  /** Moves time: the services from now on read this day from their clock. */
  private void on(LocalDate day) {
    Today.fix(day);
    ReservationService reservationService =
        new ReservationService(
            reservationRepository,
            loans,
            Clock.fixed(day.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC));
    LoanService loanService = new LoanService(loans, reservationService);
    borrow = loanService;
    giveBack = loanService;
    findLoan = loanService;
    reserve = reservationService;
    list = reservationService;
    cancel = reservationService;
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
    assertThat(list.reservations(BOOK).reservations())
        .containsExactly(new Reservation(BOOK, BOB, TODAY));
  }

  @Test
  void reservationsOfABookKeepTheOrderInWhichTheyWereMade() {
    borrow.borrow(BOOK, ALICE);

    reserve.reserve(BOOK, CAROL);
    reserve.reserve(BOOK, BOB);

    assertThat(list.reservations(BOOK).reservations())
        .extracting(Reservation::memberId)
        .containsExactly(CAROL, BOB);
  }

  @Test
  void aBookWithNoOpenLoanCannotBeReserved() {
    assertThatThrownBy(() -> reserve.reserve(BOOK, BOB))
        .isInstanceOf(BookAvailableException.class)
        .hasMessage("Book B1 is available: borrow it instead");
    assertThat(list.reservations(BOOK).reservations()).isEmpty();
  }

  @Test
  void aReturnedBookWithAnEmptyQueueCannotBeReserved() {
    borrow.borrow(BOOK, ALICE);
    giveBack.returnBook(BOOK);

    assertThatThrownBy(() -> reserve.reserve(BOOK, BOB)).isInstanceOf(BookAvailableException.class);
  }

  @Test
  void theMemberWhoHasTheBookOnLoanCannotReserveIt() {
    borrow.borrow(BOOK, ALICE);

    assertThatThrownBy(() -> reserve.reserve(BOOK, ALICE))
        .isInstanceOf(OwnLoanReservationException.class)
        .hasMessage("Member alice has book B1 on loan and cannot reserve it");
    assertThat(list.reservations(BOOK).reservations()).isEmpty();
  }

  @Test
  void aMemberCannotReserveTheSameBookTwice() {
    borrow.borrow(BOOK, ALICE);
    reserve.reserve(BOOK, BOB);
    reserve.reserve(BOOK, CAROL);

    assertThatThrownBy(() -> reserve.reserve(BOOK, BOB))
        .isInstanceOf(DuplicateReservationException.class)
        .hasMessage("Member bob has already reserved book B1");
    assertThat(list.reservations(BOOK).reservations())
        .extracting(Reservation::memberId)
        .containsExactly(BOB, CAROL);
  }

  @Test
  void aMemberCanHoldThreeActiveReservations() {
    borrowAll(BOOK, B2, B3);
    reserve.reserve(BOOK, BOB);
    reserve.reserve(B2, BOB);

    reserve.reserve(B3, BOB);

    assertThat(list.reservations(B3).reservations())
        .extracting(Reservation::memberId)
        .containsExactly(BOB);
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
    assertThat(list.reservations(B4).reservations()).isEmpty();
  }

  @Test
  void theReservationsOfOtherMembersDoNotCountTowardTheLimit() {
    borrowAll(BOOK, B2, B3, B4);
    reserve.reserve(BOOK, CAROL);
    reserve.reserve(B2, CAROL);
    reserve.reserve(B3, CAROL);

    reserve.reserve(B4, BOB);

    assertThat(list.reservations(B4).reservations())
        .extracting(Reservation::memberId)
        .containsExactly(BOB);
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

    assertThat(list.reservations(BOOK).reservations())
        .extracting(Reservation::memberId)
        .containsExactly(BOB, CAROL);
  }

  @Test
  void aReservationLeavesTheCurrentLoanUnchanged() {
    Loan loan = borrow.borrow(BOOK, ALICE);

    reserve.reserve(BOOK, BOB);

    assertThat(findLoan.findOpenLoan(BOOK)).containsSame(loan);
    assertThat(loan.getMemberId()).isEqualTo(ALICE);
    assertThat(loan.getDueDate()).isEqualTo(LocalDate.of(2030, 3, 18));
  }

  @Test
  void aReturnHoldsTheBookForTheFirstMemberUntilTheThirdOpeningDay() {
    borrow.borrow(BOOK, ALICE);
    reserve.reserve(BOOK, BOB);
    reserve.reserve(BOOK, CAROL);

    on(FRIDAY);
    giveBack.returnBook(BOOK);

    ReservationListing listing = list.reservations(BOOK);
    assertThat(listing.reservations())
        .extracting(Reservation::memberId)
        .containsExactly(BOB, CAROL);
    assertThat(listing.heldUntil()).contains(LocalDate.of(2030, 3, 12));
  }

  @Test
  void aSundayDoesNotCountInAHold() {
    borrow.borrow(BOOK, ALICE);
    reserve.reserve(BOOK, BOB);

    on(SATURDAY);
    giveBack.returnBook(BOOK);

    assertThat(list.reservations(BOOK).heldUntil()).contains(LocalDate.of(2030, 3, 13));
  }

  @Test
  void anotherMemberCannotBorrowAHeldBook() {
    returnedOnFridayWithQueue(BOB, CAROL);

    assertThatThrownBy(() -> borrow.borrow(BOOK, CAROL))
        .isInstanceOf(BookReservedException.class)
        .hasMessage("Book B1 is reserved for another member");
    assertThat(findLoan.findOpenLoan(BOOK)).isEmpty();
    assertThat(list.reservations(BOOK).reservations())
        .extracting(Reservation::memberId)
        .containsExactly(BOB, CAROL);
  }

  @Test
  void theHoldingMemberCanBorrowOnTheLastDayOfTheHoldAndTheNextMemberBecomesFirst() {
    returnedOnFridayWithQueue(BOB, CAROL);

    on(LocalDate.of(2030, 3, 12));
    Loan loan = borrow.borrow(BOOK, BOB);

    assertThat(loan.getMemberId()).isEqualTo(BOB);
    ReservationListing listing = list.reservations(BOOK);
    assertThat(listing.reservations()).extracting(Reservation::memberId).containsExactly(CAROL);
    assertThat(listing.heldUntil()).isEmpty();
  }

  @Test
  void aBorrowThatFulfilsAReservationFreesAPlaceOfTheLimit() {
    borrowAll(BOOK, B2, B3, B4);
    reserve.reserve(BOOK, BOB);
    reserve.reserve(B2, BOB);
    reserve.reserve(B3, BOB);
    giveBack.returnBook(BOOK);
    borrow.borrow(BOOK, BOB);

    reserve.reserve(B4, BOB);

    assertThat(list.reservations(B4).reservations())
        .extracting(Reservation::memberId)
        .containsExactly(BOB);
  }

  @Test
  void aReturnedBookWithAnEmptyQueueIsAvailableToEverybody() {
    borrow.borrow(BOOK, ALICE);
    giveBack.returnBook(BOOK);

    assertThat(list.reservations(BOOK).heldUntil()).isEmpty();
    assertThat(borrow.borrow(BOOK, CAROL).getMemberId()).isEqualTo(CAROL);
  }

  @Test
  void aMemberCanReserveAHeldBookAndJoinsTheBackOfTheQueue() {
    returnedOnFridayWithQueue(BOB);

    reserve.reserve(BOOK, CAROL);

    ReservationListing listing = list.reservations(BOOK);
    assertThat(listing.reservations())
        .extracting(Reservation::memberId)
        .containsExactly(BOB, CAROL);
    assertThat(listing.heldUntil()).contains(LocalDate.of(2030, 3, 12));
  }

  @Test
  void onTheNextOpeningDayAfterTheHoldTheNextMemberHoldsTheBook() {
    returnedOnFridayWithQueue(BOB, CAROL);

    on(LocalDate.of(2030, 3, 13));

    ReservationListing listing = list.reservations(BOOK);
    assertThat(listing.reservations()).extracting(Reservation::memberId).containsExactly(CAROL);
    assertThat(listing.heldUntil()).contains(LocalDate.of(2030, 3, 15));
  }

  @Test
  void afterTheHoldExpiresTheFormerHolderCannotBorrowTheBookHeldForTheNextMember() {
    returnedOnFridayWithQueue(BOB, CAROL);

    on(LocalDate.of(2030, 3, 13));

    assertThatThrownBy(() -> borrow.borrow(BOOK, BOB))
        .isInstanceOf(BookReservedException.class)
        .hasMessage("Book B1 is reserved for another member");
    assertThat(borrow.borrow(BOOK, CAROL).getMemberId()).isEqualTo(CAROL);
  }

  @Test
  void anExpiredReservationDoesNotCountTowardTheLimit() {
    borrowAll(BOOK, B2, B3, B4);
    reserve.reserve(BOOK, BOB);
    reserve.reserve(B2, BOB);
    reserve.reserve(B3, BOB);
    on(FRIDAY);
    giveBack.returnBook(BOOK);

    on(LocalDate.of(2030, 3, 13));
    reserve.reserve(B4, BOB);

    assertThat(list.reservations(B4).reservations())
        .extracting(Reservation::memberId)
        .containsExactly(BOB);
  }

  @Test
  void aReservationOnTheLastDayOfItsHoldStillCountsTowardTheLimit() {
    borrowAll(BOOK, B2, B3, B4);
    reserve.reserve(BOOK, BOB);
    reserve.reserve(B2, BOB);
    reserve.reserve(B3, BOB);
    on(FRIDAY);
    giveBack.returnBook(BOOK);

    on(LocalDate.of(2030, 3, 12));

    assertThatThrownBy(() -> reserve.reserve(B4, BOB))
        .isInstanceOf(ReservationLimitException.class);
  }

  @Test
  void aMemberWhoseReservationExpiredCanReserveAgainAndJoinsTheBackOfTheQueue() {
    returnedOnFridayWithQueue(BOB, CAROL);

    on(LocalDate.of(2030, 3, 13));
    reserve.reserve(BOOK, BOB);

    ReservationListing listing = list.reservations(BOOK);
    assertThat(listing.reservations())
        .extracting(Reservation::memberId)
        .containsExactly(CAROL, BOB);
    assertThat(listing.heldUntil()).contains(LocalDate.of(2030, 3, 15));
  }

  @Test
  void whenTheLastReservationExpiresTheBookIsAvailableToEverybody() {
    returnedOnFridayWithQueue(BOB);

    on(LocalDate.of(2030, 3, 13));

    ReservationListing listing = list.reservations(BOOK);
    assertThat(listing.reservations()).isEmpty();
    assertThat(listing.heldUntil()).isEmpty();
    assertThatThrownBy(() -> reserve.reserve(BOOK, CAROL))
        .isInstanceOf(BookAvailableException.class);
    assertThat(borrow.borrow(BOOK, CAROL).getMemberId()).isEqualTo(CAROL);
  }

  @Test
  void theFormerHolderCanBorrowTheBookOnceTheQueueIsEmpty() {
    returnedOnFridayWithQueue(BOB);

    on(LocalDate.of(2030, 3, 13));

    assertThat(borrow.borrow(BOOK, BOB).getMemberId()).isEqualTo(BOB);
  }

  @Test
  void aHoldThatPassesOnASaturdayLastsUntilTheThirdOpeningDayAfterTheSunday() {
    returnedOnSaturdayWithQueue(BOB, CAROL, DAN);

    on(LocalDate.of(2030, 3, 16));
    assertThat(list.reservations(BOOK).heldUntil()).contains(LocalDate.of(2030, 3, 16));

    on(LocalDate.of(2030, 3, 17));
    ReservationListing listing = list.reservations(BOOK);
    assertThat(listing.reservations()).extracting(Reservation::memberId).containsExactly(DAN);
    assertThat(listing.heldUntil()).contains(LocalDate.of(2030, 3, 20));
  }

  @Test
  void severalHoldsExpireInARowWhenNobodyTouchesTheBook() {
    returnedOnSaturdayWithQueue(BOB, CAROL, DAN);

    on(LocalDate.of(2030, 3, 20));

    ReservationListing listing = list.reservations(BOOK);
    assertThat(listing.reservations()).extracting(Reservation::memberId).containsExactly(DAN);
    assertThat(listing.heldUntil()).contains(LocalDate.of(2030, 3, 20));
  }

  @Test
  void theHoldsDependOnlyOnTheDatesNotOnWhenTheSystemIsUsed() {
    returnedOnSaturdayWithQueue(BOB, CAROL, DAN);

    on(LocalDate.of(2030, 3, 14));
    list.reservations(BOOK);
    on(LocalDate.of(2030, 3, 15));
    reserve.reserve(BOOK, ALICE);
    on(LocalDate.of(2030, 3, 20));

    ReservationListing listing = list.reservations(BOOK);
    assertThat(listing.reservations())
        .extracting(Reservation::memberId)
        .containsExactly(DAN, ALICE);
    assertThat(listing.heldUntil()).contains(LocalDate.of(2030, 3, 20));
  }

  @Test
  void theDayAfterTheLastHoldExpiresTheBookIsAvailable() {
    returnedOnSaturdayWithQueue(BOB, CAROL, DAN);

    on(LocalDate.of(2030, 3, 21));

    assertThat(list.reservations(BOOK).reservations()).isEmpty();
    assertThat(borrow.borrow(BOOK, BOB).getMemberId()).isEqualTo(BOB);
  }

  @Test
  void cancellingAWaitingReservationRemovesItAndKeepsTheOrderOfTheOthers() {
    borrow.borrow(BOOK, ALICE);
    reserve.reserve(BOOK, BOB);
    reserve.reserve(BOOK, CAROL);
    reserve.reserve(BOOK, DAN);

    cancel.cancel(BOOK, CAROL);

    assertThat(list.reservations(BOOK).reservations())
        .extracting(Reservation::memberId)
        .containsExactly(BOB, DAN);
  }

  @Test
  void cancellingTheHoldingReservationHoldsTheBookForTheNextMemberFromTheCancelDate() {
    returnedOnFridayWithQueue(BOB, CAROL, DAN);

    on(LocalDate.of(2030, 3, 11));
    cancel.cancel(BOOK, BOB);

    ReservationListing listing = list.reservations(BOOK);
    assertThat(listing.reservations())
        .extracting(Reservation::memberId)
        .containsExactly(CAROL, DAN);
    assertThat(listing.heldUntil()).contains(LocalDate.of(2030, 3, 14));
  }

  @Test
  void aMemberCannotCancelAReservationTheyDoNotHave() {
    borrow.borrow(BOOK, ALICE);
    reserve.reserve(BOOK, BOB);

    assertThatThrownBy(() -> cancel.cancel(BOOK, CAROL))
        .isInstanceOf(NoReservationException.class)
        .hasMessage("Member carol has no reservation for book B1");
    assertThat(list.reservations(BOOK).reservations())
        .extracting(Reservation::memberId)
        .containsExactly(BOB);
  }

  @Test
  void aSundayDoesNotCountInAHoldThatPassesOnByACancel() {
    returnedOnFridayWithQueue(BOB, CAROL);

    on(SATURDAY);
    cancel.cancel(BOOK, BOB);

    assertThat(list.reservations(BOOK).heldUntil()).contains(LocalDate.of(2030, 3, 13));
  }

  @Test
  void cancellingAWaitingReservationOfAHeldBookLeavesTheHoldUnchanged() {
    returnedOnFridayWithQueue(BOB, CAROL);

    on(LocalDate.of(2030, 3, 11));
    cancel.cancel(BOOK, CAROL);

    ReservationListing listing = list.reservations(BOOK);
    assertThat(listing.reservations()).extracting(Reservation::memberId).containsExactly(BOB);
    assertThat(listing.heldUntil()).contains(LocalDate.of(2030, 3, 12));
  }

  @Test
  void cancellingTheLastReservationOfAHeldBookMakesItAvailableToEverybody() {
    returnedOnFridayWithQueue(BOB);

    cancel.cancel(BOOK, BOB);

    ReservationListing listing = list.reservations(BOOK);
    assertThat(listing.reservations()).isEmpty();
    assertThat(listing.heldUntil()).isEmpty();
    assertThatThrownBy(() -> reserve.reserve(BOOK, CAROL))
        .isInstanceOf(BookAvailableException.class);
    assertThat(borrow.borrow(BOOK, CAROL).getMemberId()).isEqualTo(CAROL);
  }

  @Test
  void aCancelledReservationDoesNotCountTowardTheLimit() {
    borrowAll(BOOK, B2, B3, B4);
    reserve.reserve(BOOK, BOB);
    reserve.reserve(B2, BOB);
    reserve.reserve(B3, BOB);
    cancel.cancel(B2, BOB);

    reserve.reserve(B4, BOB);

    assertThat(list.reservations(B4).reservations())
        .extracting(Reservation::memberId)
        .containsExactly(BOB);
  }

  @Test
  void aMemberWhoseHoldExpiredHasNoReservationToCancel() {
    returnedOnFridayWithQueue(BOB, CAROL);

    on(LocalDate.of(2030, 3, 13));

    assertThatThrownBy(() -> cancel.cancel(BOOK, BOB)).isInstanceOf(NoReservationException.class);
  }

  private void returnedOnSaturdayWithQueue(MemberId... members) {
    borrow.borrow(BOOK, ALICE);
    for (MemberId member : members) {
      reserve.reserve(BOOK, member);
    }
    on(SATURDAY);
    giveBack.returnBook(BOOK);
  }

  private void returnedOnFridayWithQueue(MemberId... members) {
    borrow.borrow(BOOK, ALICE);
    for (MemberId member : members) {
      reserve.reserve(BOOK, member);
    }
    on(FRIDAY);
    giveBack.returnBook(BOOK);
  }
}
