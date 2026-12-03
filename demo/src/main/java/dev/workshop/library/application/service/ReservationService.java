package dev.workshop.library.application.service;

import dev.workshop.library.application.port.in.ListReservationsUseCase;
import dev.workshop.library.application.port.in.ReserveBookUseCase;
import dev.workshop.library.application.port.out.LoanRepository;
import dev.workshop.library.application.port.out.ReservationRepository;
import dev.workshop.library.domain.BookId;
import dev.workshop.library.domain.Loan;
import dev.workshop.library.domain.MemberId;
import dev.workshop.library.domain.Reservation;
import dev.workshop.library.domain.ReservationQueue;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class ReservationService implements ReserveBookUseCase, ListReservationsUseCase {

  private final ReservationRepository reservations;
  private final LoanRepository loans;
  private final Clock clock;

  public ReservationService(ReservationRepository reservations, LoanRepository loans, Clock clock) {
    this.reservations = reservations;
    this.loans = loans;
    this.clock = clock;
  }

  @Override
  public Reservation reserve(BookId bookId, MemberId memberId) {
    Optional<MemberId> borrower = loans.findOpenByBook(bookId).map(Loan::getMemberId);
    int activeReservations = reservations.findByMember(memberId).size();
    ReservationQueue queue =
        reservations
            .findByBook(bookId)
            .reserve(memberId, borrower, activeReservations, LocalDate.now(clock));
    reservations.save(queue);
    return queue.last();
  }

  @Override
  public List<Reservation> reservations(BookId bookId) {
    return reservations.findByBook(bookId).reservations();
  }
}
