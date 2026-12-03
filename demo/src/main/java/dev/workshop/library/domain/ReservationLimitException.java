package dev.workshop.library.domain;

public class ReservationLimitException extends LibraryException {

  private static final long serialVersionUID = 1L;

  public ReservationLimitException(MemberId memberId, int limit) {
    super("Member " + memberId.value() + " already has " + limit + " active reservations");
  }
}
