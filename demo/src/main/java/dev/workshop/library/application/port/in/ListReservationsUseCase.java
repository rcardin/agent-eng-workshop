package dev.workshop.library.application.port.in;

import dev.workshop.library.domain.BookId;
import dev.workshop.library.domain.Reservation;
import java.util.List;

public interface ListReservationsUseCase {

  /** The reservations of a book, in queue order: the first one is served first. */
  List<Reservation> reservations(BookId bookId);
}
