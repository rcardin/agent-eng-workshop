package dev.workshop.library.application.service;

import dev.workshop.library.adapter.out.memory.MemberDirectory;
import dev.workshop.library.application.port.in.BorrowBookUseCase;
import dev.workshop.library.application.port.in.FindLoanUseCase;
import dev.workshop.library.application.port.in.ReturnBookUseCase;
import dev.workshop.library.application.port.out.LoanRepository;
import dev.workshop.library.application.port.out.ReservationHolds;
import dev.workshop.library.domain.BookAlreadyOnLoanException;
import dev.workshop.library.domain.BookId;
import dev.workshop.library.domain.Loan;
import dev.workshop.library.domain.LoanNotFoundException;
import dev.workshop.library.domain.MemberId;
import java.util.Optional;

public class LoanService implements BorrowBookUseCase, ReturnBookUseCase, FindLoanUseCase {

  private final LoanRepository loans;
  private final ReservationHolds holds;

  public LoanService(LoanRepository loans, ReservationHolds holds) {
    this.loans = loans;
    this.holds = holds;
  }

  @Override
  public Loan borrow(BookId bookId, MemberId memberId) {
    if (loans.findOpenByBook(bookId).isPresent()) {
      throw new BookAlreadyOnLoanException(bookId);
    }
    holds.beforeBorrow(bookId, memberId);
    int days = 14;
    if ("STAFF".equals(MemberDirectory.categoryOf(memberId.value()))) {
      days = 28;
    }
    Loan loan = new Loan();
    loan.setBookId(bookId);
    loan.setMemberId(memberId);
    loan.setDueDate(Today.get().plusDays(days));
    loans.save(loan);
    return loan;
  }

  @Override
  public void returnBook(BookId bookId) {
    Loan loan = loans.findOpenByBook(bookId).orElseThrow(() -> new LoanNotFoundException(bookId));
    loan.setReturned(true);
    loans.save(loan);
    holds.afterReturn(bookId);
  }

  @Override
  public Optional<Loan> findOpenLoan(BookId bookId) {
    return loans.findOpenByBook(bookId);
  }
}
