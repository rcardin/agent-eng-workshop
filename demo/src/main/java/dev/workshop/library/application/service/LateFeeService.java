package dev.workshop.library.application.service;

import dev.workshop.library.application.port.in.LateFeeUseCase;
import dev.workshop.library.application.port.out.LoanRepository;
import dev.workshop.library.application.port.out.MemberCategories;
import dev.workshop.library.domain.BookId;
import dev.workshop.library.domain.LateFee;
import dev.workshop.library.domain.Loan;
import dev.workshop.library.domain.LoanNotFoundException;
import java.time.Clock;
import java.time.LocalDate;

public class LateFeeService implements LateFeeUseCase {

  private final LoanRepository loans;
  private final MemberCategories members;
  private final Clock clock;

  public LateFeeService(LoanRepository loans, MemberCategories members, Clock clock) {
    this.loans = loans;
    this.members = members;
    this.clock = clock;
  }

  @Override
  public long lateFeeCents(BookId bookId) {
    Loan loan = loans.findOpenByBook(bookId).orElseThrow(() -> new LoanNotFoundException(bookId));
    boolean staff = members.isStaff(loan.getMemberId());
    return LateFee.cents(loan.getDueDate(), LocalDate.now(clock), staff);
  }
}
