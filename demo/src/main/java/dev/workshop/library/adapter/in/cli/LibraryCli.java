package dev.workshop.library.adapter.in.cli;

import dev.workshop.library.application.port.in.BorrowBookUseCase;
import dev.workshop.library.application.port.in.CancelReservationUseCase;
import dev.workshop.library.application.port.in.FindLoanUseCase;
import dev.workshop.library.application.port.in.ListReservationsUseCase;
import dev.workshop.library.application.port.in.ReservationListing;
import dev.workshop.library.application.port.in.ReserveBookUseCase;
import dev.workshop.library.application.port.in.ReturnBookUseCase;
import dev.workshop.library.application.service.Today;
import dev.workshop.library.domain.BookId;
import dev.workshop.library.domain.LibraryException;
import dev.workshop.library.domain.Loan;
import dev.workshop.library.domain.MemberId;
import dev.workshop.library.domain.Reservation;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

public class LibraryCli {

  static final String USAGE =
      "Usage: borrow <book> <member> | return <book> | status <book>"
          + " | reserve <book> <member> | reservations <book> | cancel <book> <member>";

  private final BorrowBookUseCase borrowBook;
  private final ReturnBookUseCase returnBook;
  private final FindLoanUseCase findLoan;
  private final ReserveBookUseCase reserveBook;
  private final ListReservationsUseCase listReservations;
  private final CancelReservationUseCase cancelReservation;

  public LibraryCli(
      BorrowBookUseCase borrowBook,
      ReturnBookUseCase returnBook,
      FindLoanUseCase findLoan,
      ReserveBookUseCase reserveBook,
      ListReservationsUseCase listReservations,
      CancelReservationUseCase cancelReservation) {
    this.borrowBook = borrowBook;
    this.returnBook = returnBook;
    this.findLoan = findLoan;
    this.reserveBook = reserveBook;
    this.listReservations = listReservations;
    this.cancelReservation = cancelReservation;
  }

  public String handle(String line) {
    String[] words = line.trim().split("\\s+");
    try {
      if (words.length == 3 && "borrow".equals(words[0])) {
        Loan loan = borrowBook.borrow(new BookId(words[1]), new MemberId(words[2]));
        return "Book " + words[1] + " is due on " + loan.getDueDate();
      }
      if (words.length == 2 && "return".equals(words[0])) {
        returnBook.returnBook(new BookId(words[1]));
        return "Book " + words[1] + " returned";
      }
      if (words.length == 2 && "status".equals(words[0])) {
        return status(words[1]);
      }
      return reservationCommand(words);
    } catch (LibraryException e) {
      return "Error: " + e.getMessage();
    }
  }

  private String reservationCommand(String[] words) {
    if (words.length == 3 && "reserve".equals(words[0])) {
      reserveBook.reserve(new BookId(words[1]), new MemberId(words[2]));
      return "Book " + words[1] + " reserved for " + words[2];
    }
    if (words.length == 2 && "reservations".equals(words[0])) {
      return reservations(words[1]);
    }
    return cancelCommand(words);
  }

  private String cancelCommand(String[] words) {
    if (words.length == 3 && "cancel".equals(words[0])) {
      cancelReservation.cancel(new BookId(words[1]), new MemberId(words[2]));
      return "Reservation of book " + words[1] + " for " + words[2] + " cancelled";
    }
    return USAGE;
  }

  private String reservations(String book) {
    ReservationListing listing = listReservations.reservations(new BookId(book));
    List<Reservation> queue = listing.reservations();
    if (queue.isEmpty()) {
      return "No reservations for book " + book;
    }
    StringBuilder lines = new StringBuilder();
    lines.append("1. ").append(queue.getFirst().memberId().value());
    listing.heldUntil().ifPresent(day -> lines.append(" (held until ").append(day).append(')'));
    for (int position = 2; position <= queue.size(); position++) {
      lines.append('\n').append(position).append(". ");
      lines.append(queue.get(position - 1).memberId().value());
    }
    return lines.toString();
  }

  private String status(String book) {
    Optional<Loan> found = findLoan.findOpenLoan(new BookId(book));
    if (found.isEmpty()) {
      return "Book " + book + " is available";
    }
    Loan loan = found.get();
    LocalDate today = Today.get();
    if (today.isAfter(loan.getDueDate())) {
      long days = ChronoUnit.DAYS.between(loan.getDueDate(), today);
      return "Book " + book + " is OVERDUE by " + days + " days";
    }
    return "Book " + book + " is due on " + loan.getDueDate();
  }
}
