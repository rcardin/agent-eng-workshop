package dev.workshop.library.domain;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The reservations of one book, first come, first served. The order is the order of insertion, the
 * same for students and staff.
 *
 * @param holdStart the day on which the current hold of the first member started, empty if the book
 *     is not held
 */
public record ReservationQueue(
    BookId bookId, List<Reservation> reservations, Optional<LocalDate> holdStart) {

  /** The most active reservations that one member can hold, across all books. */
  public static final int MAX_ACTIVE_RESERVATIONS = 3;

  public ReservationQueue {
    reservations = List.copyOf(reservations);
  }

  public static ReservationQueue empty(BookId bookId) {
    return new ReservationQueue(bookId, List.of(), Optional.empty());
  }

  /**
   * A new queue with a reservation of the member at the back.
   *
   * @param borrower the member who has the book on loan, empty if the book is not on loan
   * @param activeReservations how many active reservations the member holds, across all books
   */
  public ReservationQueue reserve(
      MemberId memberId, Optional<MemberId> borrower, int activeReservations, LocalDate today) {
    if (borrower.isEmpty() && holdStart.isEmpty()) {
      throw new BookAvailableException(bookId);
    }
    if (borrower.equals(Optional.of(memberId))) {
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
    return new ReservationQueue(bookId, added, holdStart);
  }

  /**
   * A new queue in which the book, just returned, is held for the first member from today. An empty
   * queue stays empty and the book is available to everybody.
   */
  public ReservationQueue startHold(LocalDate today) {
    if (reservations.isEmpty()) {
      return this;
    }
    return new ReservationQueue(bookId, reservations, Optional.of(today));
  }

  /**
   * A new queue after a borrow of the book by the member. If the book is held for the member, the
   * borrow fulfils the reservation and the next member becomes first.
   *
   * @throws BookReservedException if the book is held for another member
   */
  public ReservationQueue borrowBy(MemberId memberId) {
    if (holdStart.isEmpty()) {
      return this;
    }
    if (!reservations.getFirst().memberId().equals(memberId)) {
      throw new BookReservedException(bookId);
    }
    return withoutFirst();
  }

  /**
   * The queue as it is today. Each hold that ended before today has expired: its reservation is
   * removed and the hold passes to the next member, from the last day of the expired hold. Several
   * holds can expire in a row; the result depends only on the dates.
   */
  public ReservationQueue advance(LocalDate today) {
    ReservationQueue queue = this;
    while (queue.holdHasExpiredOn(today)) {
      queue = queue.passHold();
    }
    return queue;
  }

  private boolean holdHasExpiredOn(LocalDate today) {
    return heldUntil().filter(today::isAfter).isPresent();
  }

  private ReservationQueue passHold() {
    return withoutFirst().startHold(heldUntil().orElseThrow());
  }

  /** The queue without its first reservation, and not held. */
  private ReservationQueue withoutFirst() {
    return new ReservationQueue(
        bookId, reservations.subList(1, reservations.size()), Optional.empty());
  }

  /** The last day of the current hold, empty if the book is not held. */
  public Optional<LocalDate> heldUntil() {
    return holdStart.map(OpeningDays::lastDayOfHold);
  }

  public boolean hasReservationOf(MemberId memberId) {
    return reservations.stream().anyMatch(reservation -> reservation.memberId().equals(memberId));
  }

  public Reservation last() {
    return reservations.getLast();
  }
}
