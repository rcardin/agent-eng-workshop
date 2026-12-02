package dev.workshop.library.adapter.out.memory;

import static org.assertj.core.api.Assertions.assertThat;

import dev.workshop.library.domain.BookId;
import dev.workshop.library.domain.Loan;
import dev.workshop.library.domain.MemberId;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class InMemoryLoanRepositoryTest {

  private static final BookId BOOK = new BookId("B1");
  private static final Loan LOAN =
      Loan.start(BOOK, new MemberId("alice"), LocalDate.of(2026, 12, 1));

  private final InMemoryLoanRepository loans = new InMemoryLoanRepository();

  @Test
  void anUnknownBookHasNoOpenLoan() {
    assertThat(loans.findOpenByBook(BOOK)).isEmpty();
  }

  @Test
  void aSavedLoanIsFoundByItsBook() {
    loans.save(LOAN);

    assertThat(loans.findOpenByBook(BOOK)).contains(LOAN);
  }

  @Test
  void aReturnedLoanIsNotOpen() {
    loans.save(LOAN);
    loans.save(LOAN.markReturned());

    assertThat(loans.findOpenByBook(BOOK)).isEmpty();
  }
}
