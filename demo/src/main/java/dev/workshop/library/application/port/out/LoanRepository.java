package dev.workshop.library.application.port.out;

import dev.workshop.library.domain.BookId;
import dev.workshop.library.domain.Loan;
import java.util.Optional;

public interface LoanRepository {

  Optional<Loan> findOpenByBook(BookId bookId);

  void save(Loan loan);
}
