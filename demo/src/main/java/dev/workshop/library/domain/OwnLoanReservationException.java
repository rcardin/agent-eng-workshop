package dev.workshop.library.domain;

public class OwnLoanReservationException extends LibraryException {

  private static final long serialVersionUID = 1L;

  public OwnLoanReservationException(BookId bookId, MemberId memberId) {
    super(
        "Member "
            + memberId.value()
            + " has book "
            + bookId.value()
            + " on loan and cannot reserve it");
  }
}
