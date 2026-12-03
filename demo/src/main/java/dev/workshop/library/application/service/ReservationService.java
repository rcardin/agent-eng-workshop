package dev.workshop.library.application.service;

import dev.workshop.library.application.port.in.CancelReservationUseCase;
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
    implements ReserveBookUseCase,
        ListReservationsUseCase,
        CancelReservationUseCase,
        ReservationHolds {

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
    LocalDate today = LocalDate.now(clock);
    int activeReservations =
        (int)
            reservations.findByMember(memberId).stream()
                .map(queue -> queue.advance(today))
                .filter(queue -> queue.hasReservationOf(memberId))
                .count();
    ReservationQueue queue = current(bookId).reserve(memberId, borrower, activeReservations, today);
    reservations.save(queue);
    return queue.last();
  }

  @Override
  public ReservationListing reservations(BookId bookId) {
    ReservationQueue queue = current(bookId);
    return new ReservationListing(queue.reservations(), queue.heldUntil());
  }

  @Override
  public void cancel(BookId bookId, MemberId memberId) {
    reservations.save(current(bookId).cancel(memberId, LocalDate.now(clock)));
  }

  @Override
  public void beforeBorrow(BookId bookId, MemberId memberId) {
    reservations.save(current(bookId).borrowBy(memberId));
  }

  @Override
  public void afterReturn(BookId bookId) {
    reservations.save(current(bookId).startHold(LocalDate.now(clock)));
  }

  /** The queue of the book as it is today, with the expired holds removed. */
  private ReservationQueue current(BookId bookId) {
    return reservations.findByBook(bookId).advance(LocalDate.now(clock));
  }
}
