package dev.workshop.library.domain;

public class LoanNotFoundException extends LibraryException {

  private static final long serialVersionUID = 1L;

  public LoanNotFoundException(BookId bookId) {
    super("Book " + bookId.value() + " is not on loan");
  }
}
