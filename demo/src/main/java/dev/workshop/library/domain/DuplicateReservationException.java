package dev.workshop.library.domain;

public class DuplicateReservationException extends LibraryException {

  private static final long serialVersionUID = 1L;

  public DuplicateReservationException(BookId bookId, MemberId memberId) {
    super("Member " + memberId.value() + " has already reserved book " + bookId.value());
  }
}
