package dev.workshop.library.adapter.out.memory;

import static org.assertj.core.api.Assertions.assertThat;

import dev.workshop.library.domain.BookId;
import dev.workshop.library.domain.Loan;
import org.junit.jupiter.api.Test;

class InMemoryLoanRepositoryTest {

  private static final BookId BOOK = new BookId("B1");

  private final InMemoryLoanRepository loans = new InMemoryLoanRepository();

  @Test
  void testFind() {
    assertThat(loans.findOpenByBook(BOOK)).isEmpty();

    Loan loan = new Loan();
    loan.setBookId(BOOK);
    loans.save(loan);
    assertThat(loans.findOpenByBook(BOOK)).containsSame(loan);

    loan.setReturned(true);
    assertThat(loans.findOpenByBook(BOOK)).isEmpty();
  }

  @Test
  void testMemberDirectory() {
    MemberDirectory.register("bob", "STAFF");

    assertThat(MemberDirectory.categoryOf("bob")).isEqualTo("STAFF");
    assertThat(MemberDirectory.categoryOf("alice")).isEqualTo("STUDENT");

    MemberDirectory.clear();
    assertThat(MemberDirectory.categoryOf("bob")).isEqualTo("STUDENT");
  }
}
