package dev.workshop.library.domain;

/** Base class for all violations of a library rule. */
public class LibraryException extends RuntimeException {

  private static final long serialVersionUID = 1L;

  public LibraryException(String message) {
    super(message);
  }
}
