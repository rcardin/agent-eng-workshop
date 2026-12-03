package dev.workshop.library.adapter.out.memory;

import dev.workshop.library.application.port.out.ReservationRepository;
import dev.workshop.library.domain.BookId;
import dev.workshop.library.domain.MemberId;
import dev.workshop.library.domain.ReservationQueue;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InMemoryReservationRepository implements ReservationRepository {

  private final Map<BookId, ReservationQueue> queueByBook = new HashMap<>();

  @Override
  public ReservationQueue findByBook(BookId bookId) {
    return queueByBook.getOrDefault(bookId, ReservationQueue.empty(bookId));
  }

  @Override
  public List<ReservationQueue> findByMember(MemberId memberId) {
    return queueByBook.values().stream().filter(queue -> queue.hasReservationOf(memberId)).toList();
  }

  @Override
  public void save(ReservationQueue queue) {
    queueByBook.put(queue.bookId(), queue);
  }
}
