package dev.workshop.library.application.port.in;

import dev.workshop.library.domain.BookId;

public interface ListReservationsUseCase {

  /** The reservations of a book, in queue order: the first one is served first. */
  ReservationListing reservations(BookId bookId);
}
