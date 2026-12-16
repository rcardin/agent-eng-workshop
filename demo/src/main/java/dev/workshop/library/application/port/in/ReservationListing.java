package dev.workshop.library.application.port.in;

import dev.workshop.library.domain.Reservation;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * The reservations of a book in queue order, and the last day of the hold of the first one, empty
 * if the book is not held.
 */
public record ReservationListing(List<Reservation> reservations, Optional<LocalDate> heldUntil) {

  public ReservationListing {
    reservations = List.copyOf(reservations);
  }
}
