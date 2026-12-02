package dev.workshop.library.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.workshop.library.adapter.out.memory.InMemoryLoanRepository;
import dev.workshop.library.domain.BookAlreadyOnLoanException;
import dev.workshop.library.domain.BookId;
import dev.workshop.library.domain.Loan;
import dev.workshop.library.domain.LoanNotFoundException;
import dev.workshop.library.domain.MemberId;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class LoanServiceTest {

  private static final BookId BOOK = new BookId("B1");
  private static final MemberId ALICE = new MemberId("alice");
  private static final MemberId BOB = new MemberId("bob");

  private final InMemoryLoanRepository loans = new InMemoryLoanRepository();
  private final Clock clock = Clock.fixed(Instant.parse("2026-12-01T10:00:00Z"), ZoneOffset.UTC);
  private final LoanService service = new LoanService(loans, clock);

  @Test
  void borrowingAFreeBookStartsALoanFromToday() {
    Loan loan = service.borrow(BOOK, ALICE);

    assertThat(loan).isEqualTo(new Loan(BOOK, ALICE, LocalDate.of(2026, 12, 15), false));
    assertThat(loans.findOpenByBook(BOOK)).contains(loan);
  }

  @Test
  void aBookOnLoanCannotBeBorrowedAgain() {
    service.borrow(BOOK, ALICE);

    assertThatThrownBy(() -> service.borrow(BOOK, BOB))
        .isInstanceOf(BookAlreadyOnLoanException.class)
        .hasMessage("Book B1 is already on loan");
  }

  @Test
  void aReturnedBookCanBeBorrowedAgain() {
    service.borrow(BOOK, ALICE);
    service.returnBook(BOOK);

    assertThat(loans.findOpenByBook(BOOK)).isEmpty();
    assertThat(service.borrow(BOOK, BOB).memberId()).isEqualTo(BOB);
  }

  @Test
  void aBookThatIsNotOnLoanCannotBeReturned() {
    assertThatThrownBy(() -> service.returnBook(BOOK))
        .isInstanceOf(LoanNotFoundException.class)
        .hasMessage("Book B1 is not on loan");
  }
}
