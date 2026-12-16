package dev.workshop.library.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.workshop.library.adapter.out.memory.InMemoryLoanRepository;
import dev.workshop.library.adapter.out.memory.InMemoryReservationRepository;
import dev.workshop.library.adapter.out.memory.MemberDirectory;
import dev.workshop.library.domain.BookAlreadyOnLoanException;
import dev.workshop.library.domain.BookId;
import dev.workshop.library.domain.Loan;
import dev.workshop.library.domain.LoanNotFoundException;
import dev.workshop.library.domain.MemberId;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LoanServiceTest {

  private static final BookId BOOK = new BookId("B1");
  private static final MemberId ALICE = new MemberId("alice");
  private static final MemberId BOB = new MemberId("bob");

  private int saves;
  private final InMemoryLoanRepository loans =
      new InMemoryLoanRepository() {
        @Override
        public void save(Loan loan) {
          saves++;
          super.save(loan);
        }
      };
  private final LoanService service =
      new LoanService(
          loans,
          new ReservationService(
              new InMemoryReservationRepository(),
              loans,
              Clock.fixed(Instant.parse("2030-03-04T00:00:00Z"), ZoneOffset.UTC)));

  @BeforeEach
  void setUp() {
    Today.fix(LocalDate.of(2030, 3, 4));
    MemberDirectory.register("bob", "STAFF");
  }

  @AfterEach
  void tearDown() {
    Today.reset();
    MemberDirectory.clear();
  }

  @Test
  void testBorrow() {
    Loan loan = service.borrow(BOOK, ALICE);

    assertThat(loan.getBookId()).isEqualTo(BOOK);
    assertThat(loan.getMemberId()).isEqualTo(ALICE);
    assertThat(loan.getDueDate()).isEqualTo(LocalDate.of(2030, 3, 18));
    assertThat(loan.isReturned()).isFalse();
    assertThat(service.findOpenLoan(BOOK)).containsSame(loan);
  }

  @Test
  void testBorrowStaff() {
    assertThat(service.borrow(BOOK, BOB).getDueDate()).isEqualTo(LocalDate.of(2030, 4, 1));
  }

  @Test
  void testBorrowTwice() {
    service.borrow(BOOK, ALICE);

    assertThatThrownBy(() -> service.borrow(BOOK, BOB))
        .isInstanceOf(BookAlreadyOnLoanException.class)
        .hasMessage("Book B1 is already on loan");
  }

  @Test
  void testReturn() {
    Loan loan = service.borrow(BOOK, ALICE);
    service.returnBook(BOOK);

    assertThat(loan.isReturned()).isTrue();
    assertThat(saves).isEqualTo(2);
    assertThat(service.findOpenLoan(BOOK)).isEmpty();
    assertThat(service.borrow(BOOK, BOB).getMemberId()).isEqualTo(BOB);
  }

  @Test
  void testReturnNotOnLoan() {
    assertThatThrownBy(() -> service.returnBook(BOOK))
        .isInstanceOf(LoanNotFoundException.class)
        .hasMessage("Book B1 is not on loan");
  }
}
