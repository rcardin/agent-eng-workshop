package dev.workshop.library.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class LoanTest {

  private static final LocalDate TODAY = LocalDate.of(2026, 12, 1);
  private static final BookId BOOK = new BookId("B1");
  private static final MemberId MEMBER = new MemberId("M1");

  @Test
  void aNewLoanIsDueAfterFourteenDays() {
    Loan loan = Loan.start(BOOK, MEMBER, TODAY);

    assertThat(loan.dueDate()).isEqualTo(LocalDate.of(2026, 12, 15));
    assertThat(loan.returned()).isFalse();
    assertThat(loan.bookId()).isEqualTo(BOOK);
    assertThat(loan.memberId()).isEqualTo(MEMBER);
  }

  @Test
  void aReturnedLoanKeepsItsData() {
    Loan returned = Loan.start(BOOK, MEMBER, TODAY).markReturned();

    assertThat(returned).isEqualTo(new Loan(BOOK, MEMBER, LocalDate.of(2026, 12, 15), true));
  }

  @Test
  void aLoanIsNotOverdueOnItsDueDate() {
    Loan loan = Loan.start(BOOK, MEMBER, TODAY);

    assertThat(loan.isOverdue(loan.dueDate())).isFalse();
  }

  @Test
  void aLoanIsOverdueTheDayAfterItsDueDate() {
    Loan loan = Loan.start(BOOK, MEMBER, TODAY);

    assertThat(loan.isOverdue(loan.dueDate().plusDays(1))).isTrue();
  }

  @Test
  void aReturnedLoanIsNeverOverdue() {
    Loan returned = Loan.start(BOOK, MEMBER, TODAY).markReturned();

    assertThat(returned.isOverdue(returned.dueDate().plusDays(30))).isFalse();
  }
}
