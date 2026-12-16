package dev.workshop.library.domain;

public class NoReservationException extends LibraryException {

  private static final long serialVersionUID = 1L;

  public NoReservationException(BookId bookId, MemberId memberId) {
    super("Member " + memberId.value() + " has no reservation for book " + bookId.value());
  }
}
