package dev.workshop.library.domain;

public class BookReservedException extends LibraryException {

  private static final long serialVersionUID = 1L;

  public BookReservedException(BookId bookId) {
    super("Book " + bookId.value() + " is reserved for another member");
  }
}
