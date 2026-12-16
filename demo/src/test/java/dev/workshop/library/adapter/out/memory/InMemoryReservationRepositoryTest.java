package dev.workshop.library.adapter.out.memory;

import static org.assertj.core.api.Assertions.assertThat;

import dev.workshop.library.domain.BookId;
import dev.workshop.library.domain.MemberId;
import dev.workshop.library.domain.ReservationQueue;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class InMemoryReservationRepositoryTest {

  private static final BookId B1 = new BookId("B1");
  private static final BookId B2 = new BookId("B2");
  private static final MemberId ALICE = new MemberId("alice");
  private static final MemberId BOB = new MemberId("bob");
  private static final LocalDate TODAY = LocalDate.of(2030, 3, 4);

  private final InMemoryReservationRepository reservations = new InMemoryReservationRepository();

  @Test
  void aBookThatNobodyReservedHasAnEmptyQueue() {
    assertThat(reservations.findByBook(B1)).isEqualTo(ReservationQueue.empty(B1));
    assertThat(reservations.findByMember(BOB)).isEmpty();
  }

  @Test
  void aSavedQueueIsFoundByItsBookAndByItsMembers() {
    ReservationQueue queue = ReservationQueue.empty(B1).reserve(BOB, Optional.of(ALICE), 0, TODAY);
    reservations.save(queue);
    reservations.save(ReservationQueue.empty(B2));

    assertThat(reservations.findByBook(B1)).isEqualTo(queue);
    assertThat(reservations.findByMember(BOB)).containsExactly(queue);
    assertThat(reservations.findByMember(ALICE)).isEmpty();
  }
}
