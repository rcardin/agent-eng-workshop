package dev.workshop.library.application.service;

import dev.workshop.library.application.port.in.CalculateLateFeeUseCase;
import dev.workshop.library.application.port.out.LoanRepository;
import dev.workshop.library.application.port.out.MemberCategories;
import dev.workshop.library.domain.BookId;
import dev.workshop.library.domain.LateFee;
import dev.workshop.library.domain.Loan;
import dev.workshop.library.domain.LoanNotFoundException;
import dev.workshop.library.domain.Money;
import java.time.Clock;
import java.time.LocalDate;

public class LateFeeService implements CalculateLateFeeUseCase {

  private final LoanRepository loans;
  private final MemberCategories members;
  private final Clock clock;

  public LateFeeService(LoanRepository loans, MemberCategories members, Clock clock) {
    this.loans = loans;
    this.members = members;
    this.clock = clock;
  }

  @Override
  public Money lateFeeFor(BookId bookId) {
    Loan loan = loans.findOpenByBook(bookId).orElseThrow(() -> new LoanNotFoundException(bookId));
    return LateFee.forLoan(
        members.categoryOf(loan.getMemberId()), loan.getDueDate(), LocalDate.now(clock));
  }
}
