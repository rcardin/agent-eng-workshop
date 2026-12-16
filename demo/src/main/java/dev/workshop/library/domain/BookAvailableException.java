package dev.workshop.library.domain;

public class BookAvailableException extends LibraryException {

  private static final long serialVersionUID = 1L;

  public BookAvailableException(BookId bookId) {
    super("Book " + bookId.value() + " is available: borrow it instead");
  }
}
