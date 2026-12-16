package dev.workshop.library.application.port.out;

import dev.workshop.library.domain.BookId;
import dev.workshop.library.domain.MemberId;
import dev.workshop.library.domain.ReservationQueue;
import java.util.List;

public interface ReservationRepository {

  /** The queue of a book; an empty queue if nobody has reserved it. */
  ReservationQueue findByBook(BookId bookId);

  /** The queues in which the member has a reservation. */
  List<ReservationQueue> findByMember(MemberId memberId);

  void save(ReservationQueue queue);
}
