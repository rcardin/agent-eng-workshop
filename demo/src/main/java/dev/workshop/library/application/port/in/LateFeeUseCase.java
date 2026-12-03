package dev.workshop.library.application.port.in;

import dev.workshop.library.domain.BookId;

public interface LateFeeUseCase {

  /** The late fee, in euro cents, that the member owes today for the open loan of a book. */
  long lateFeeInCents(BookId bookId);
}
