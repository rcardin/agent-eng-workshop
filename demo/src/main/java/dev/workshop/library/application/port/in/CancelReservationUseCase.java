package dev.workshop.library.application.port.in;

import dev.workshop.library.domain.BookId;
import dev.workshop.library.domain.MemberId;

public interface CancelReservationUseCase {

  /**
   * Cancels the reservation of the member for the book. If the reservation holds the book, the hold
   * passes to the next member from today.
   */
  void cancel(BookId bookId, MemberId memberId);
}
