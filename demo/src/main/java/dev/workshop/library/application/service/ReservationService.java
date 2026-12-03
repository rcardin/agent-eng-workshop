package dev.workshop.library.application.service;

import dev.workshop.library.application.port.in.ListReservationsUseCase;
import dev.workshop.library.application.port.in.ReservationListing;
import dev.workshop.library.application.port.in.ReserveBookUseCase;
import dev.workshop.library.application.port.out.LoanRepository;
import dev.workshop.library.application.port.out.ReservationHolds;
import dev.workshop.library.application.port.out.ReservationRepository;
import dev.workshop.library.domain.BookId;
import dev.workshop.library.domain.Loan;
import dev.workshop.library.domain.MemberId;
import dev.workshop.library.domain.Reservation;
import dev.workshop.library.domain.ReservationQueue;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Optional;

public class ReservationService
    implements ReserveBookUseCase, ListReservationsUseCase, ReservationHolds {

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
  public ReservationListing reservations(BookId bookId) {
    ReservationQueue queue = reservations.findByBook(bookId);
    return new ReservationListing(queue.reservations(), queue.heldUntil());
  }

  @Override
  public void beforeBorrow(BookId bookId, MemberId memberId) {
    reservations.save(reservations.findByBook(bookId).borrowBy(memberId));
  }

  @Override
  public void afterReturn(BookId bookId) {
    reservations.save(reservations.findByBook(bookId).startHold(LocalDate.now(clock)));
  }
}
