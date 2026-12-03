package dev.workshop.library.application.port.in;

import dev.workshop.library.domain.BookId;
import dev.workshop.library.domain.MemberId;
import dev.workshop.library.domain.Reservation;

public interface ReserveBookUseCase {

  Reservation reserve(BookId bookId, MemberId memberId);
}
