package dev.workshop.library.application.port.in;

import dev.workshop.library.domain.BookId;

public interface LateFeeUseCase {

  /**
   * The late fee in euro cents that the member owes today for the open loan of the book.
   *
   * @throws dev.workshop.library.domain.LoanNotFoundException if the book has no open loan
   */
  long lateFeeCents(BookId bookId);
}
