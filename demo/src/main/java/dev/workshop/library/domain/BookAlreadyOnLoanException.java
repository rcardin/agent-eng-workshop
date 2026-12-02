package dev.workshop.library.domain;

public class BookAlreadyOnLoanException extends LibraryException {

  private static final long serialVersionUID = 1L;

  public BookAlreadyOnLoanException(BookId bookId) {
    super("Book " + bookId.value() + " is already on loan");
  }
}
