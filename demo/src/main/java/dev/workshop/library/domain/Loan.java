package dev.workshop.library.domain;

import java.time.LocalDate;

public class Loan {

  private BookId bookId;
  private MemberId memberId;
  private LocalDate dueDate;
  private boolean returned;

  public BookId getBookId() {
    return bookId;
  }

  public void setBookId(BookId bookId) {
    this.bookId = bookId;
  }

  public MemberId getMemberId() {
    return memberId;
  }

  public void setMemberId(MemberId memberId) {
    this.memberId = memberId;
  }

  public LocalDate getDueDate() {
    return dueDate;
  }

  public void setDueDate(LocalDate dueDate) {
    this.dueDate = dueDate;
  }

  public boolean isReturned() {
    return returned;
  }

  public void setReturned(boolean returned) {
    this.returned = returned;
  }
}
