package dev.workshop.library.domain;

import java.time.LocalDate;

/** A book on loan to a member. Immutable: each change returns a new loan. */
public record Loan(BookId bookId, MemberId memberId, LocalDate dueDate, boolean returned) {

  public static final int LOAN_DAYS = 14;

  public static Loan start(BookId bookId, MemberId memberId, LocalDate today) {
    return new Loan(bookId, memberId, today.plusDays(LOAN_DAYS), false);
  }

  public Loan markReturned() {
    return new Loan(bookId, memberId, dueDate, true);
  }

  public boolean isOverdue(LocalDate today) {
    return !returned && today.isAfter(dueDate);
  }
}
