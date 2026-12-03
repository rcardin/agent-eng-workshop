package dev.workshop.library.application.port.out;

import dev.workshop.library.domain.BookId;
import dev.workshop.library.domain.MemberId;

/** What the loans need from the reservations: the holds of returned books. */
public interface ReservationHolds {

  /**
   * Called before a borrow of a book with no open loan. Rejects the borrow if the book is held for
   * another member; fulfils the reservation if it is held for this member.
   */
  void beforeBorrow(BookId bookId, MemberId memberId);

  /** Called after a return: starts the hold of the first member of the queue, if any. */
  void afterReturn(BookId bookId);
}
