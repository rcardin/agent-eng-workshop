package dev.workshop.library.application.port.in;

import dev.workshop.library.domain.BookId;
import dev.workshop.library.domain.Loan;
import java.util.Optional;

public interface FindLoanUseCase {

  Optional<Loan> findOpenLoan(BookId bookId);
}
