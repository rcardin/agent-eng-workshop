package dev.workshop.library.application.service;

import dev.workshop.library.application.port.in.BorrowBookUseCase;
import dev.workshop.library.application.port.in.ReturnBookUseCase;
import dev.workshop.library.application.port.out.LoanRepository;
import dev.workshop.library.domain.BookAlreadyOnLoanException;
import dev.workshop.library.domain.BookId;
import dev.workshop.library.domain.Loan;
import dev.workshop.library.domain.LoanNotFoundException;
import dev.workshop.library.domain.MemberId;
import java.time.Clock;
import java.time.LocalDate;

/** Orchestrates the use cases. The rules themselves are in the domain. */
public class LoanService implements BorrowBookUseCase, ReturnBookUseCase {

  private final LoanRepository loans;
  private final Clock clock;

  public LoanService(LoanRepository loans, Clock clock) {
    this.loans = loans;
    this.clock = clock;
  }

  @Override
  public Loan borrow(BookId bookId, MemberId memberId) {
    if (loans.findOpenByBook(bookId).isPresent()) {
      throw new BookAlreadyOnLoanException(bookId);
    }
    Loan loan = Loan.start(bookId, memberId, LocalDate.now(clock));
    loans.save(loan);
    return loan;
  }

  @Override
  public void returnBook(BookId bookId) {
    Loan loan = loans.findOpenByBook(bookId).orElseThrow(() -> new LoanNotFoundException(bookId));
    loans.save(loan.markReturned());
  }
}
