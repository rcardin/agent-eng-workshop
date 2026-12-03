package dev.workshop.library.domain;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The reservations of one book, first come, first served. The order is the order of insertion, the
 * same for students and staff.
 */
public record ReservationQueue(BookId bookId, List<Reservation> reservations) {

  /** The most active reservations that one member can hold, across all books. */
  public static final int MAX_ACTIVE_RESERVATIONS = 3;

  public ReservationQueue {
    reservations = List.copyOf(reservations);
  }

  public static ReservationQueue empty(BookId bookId) {
    return new ReservationQueue(bookId, List.of());
  }

  /**
   * A new queue with a reservation of the member at the back.
   *
   * @param borrower the member who has the book on loan, empty if the book is not on loan
   * @param activeReservations how many active reservations the member holds, across all books
   */
  public ReservationQueue reserve(
      MemberId memberId, Optional<MemberId> borrower, int activeReservations, LocalDate today) {
    if (borrower.isEmpty()) {
      throw new BookAvailableException(bookId);
    }
    if (borrower.get().equals(memberId)) {
      throw new OwnLoanReservationException(bookId, memberId);
    }
    if (hasReservationOf(memberId)) {
      throw new DuplicateReservationException(bookId, memberId);
    }
    if (activeReservations >= MAX_ACTIVE_RESERVATIONS) {
      throw new ReservationLimitException(memberId, MAX_ACTIVE_RESERVATIONS);
    }
    List<Reservation> added = new ArrayList<>(reservations);
    added.add(new Reservation(bookId, memberId, today));
    return new ReservationQueue(bookId, added);
  }

  public boolean hasReservationOf(MemberId memberId) {
    return reservations.stream().anyMatch(reservation -> reservation.memberId().equals(memberId));
  }

  public Reservation last() {
    return reservations.getLast();
  }
}
