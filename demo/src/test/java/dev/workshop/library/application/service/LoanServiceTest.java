package dev.workshop.library.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.workshop.library.adapter.out.memory.InMemoryLoanRepository;
import dev.workshop.library.adapter.out.memory.MemberDirectory;
import dev.workshop.library.domain.BookAlreadyOnLoanException;
import dev.workshop.library.domain.BookId;
import dev.workshop.library.domain.Loan;
import dev.workshop.library.domain.LoanNotFoundException;
import dev.workshop.library.domain.MemberId;
import java.math.BigDecimal;
import java.time.LocalDate;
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
  private final LoanService service = new LoanService(loans);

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

  @Test
  void testLateFee() {
    service.borrow(BOOK, ALICE); // due 2030-03-18

    Today.fix(LocalDate.of(2030, 3, 18));
    assertThat(service.lateFee(BOOK)).isEqualTo(new BigDecimal("0.00"));

    Today.fix(LocalDate.of(2030, 3, 28)); // 10 days late: 7 * 0.50 + 3 * 1.00
    assertThat(service.lateFee(BOOK)).isEqualTo(new BigDecimal("6.50"));

    Today.fix(LocalDate.of(2030, 6, 1));
    assertThat(service.lateFee(BOOK)).isEqualTo(new BigDecimal("20.00"));
  }

  @Test
  void testLateFeeStaff() {
    service.borrow(BOOK, BOB); // due 2030-04-01

    Today.fix(LocalDate.of(2030, 5, 1));
    assertThat(service.lateFee(BOOK)).isEqualTo(new BigDecimal("0.00"));
  }

  @Test
  void testLateFeeNotOnLoan() {
    assertThatThrownBy(() -> service.lateFee(BOOK))
        .isInstanceOf(LoanNotFoundException.class)
        .hasMessage("Book B1 is not on loan");
  }
}
