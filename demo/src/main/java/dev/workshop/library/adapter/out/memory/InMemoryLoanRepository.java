package dev.workshop.library.adapter.out.memory;

import dev.workshop.library.application.port.out.LoanRepository;
import dev.workshop.library.domain.BookId;
import dev.workshop.library.domain.Loan;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Keeps the most recent loan of each book in memory. */
public class InMemoryLoanRepository implements LoanRepository {

  private final Map<BookId, Loan> latestLoanByBook = new HashMap<>();

  @Override
  public Optional<Loan> findOpenByBook(BookId bookId) {
    return Optional.ofNullable(latestLoanByBook.get(bookId)).filter(loan -> !loan.returned());
  }

  @Override
  public void save(Loan loan) {
    latestLoanByBook.put(loan.bookId(), loan);
  }
}
