package dev.workshop.library.application.port.in;

import dev.workshop.library.domain.BookId;
import dev.workshop.library.domain.Money;

public interface CalculateLateFeeUseCase {

  /**
   * The late fee that the member owes today for the open loan of a book.
   *
   * @throws dev.workshop.library.domain.LoanNotFoundException if the book is not on loan
   */
  Money lateFeeFor(BookId bookId);
}
