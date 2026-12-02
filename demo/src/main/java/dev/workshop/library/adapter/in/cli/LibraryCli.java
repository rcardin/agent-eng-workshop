package dev.workshop.library.adapter.in.cli;

import dev.workshop.library.application.port.in.BorrowBookUseCase;
import dev.workshop.library.application.port.in.ReturnBookUseCase;
import dev.workshop.library.domain.BookId;
import dev.workshop.library.domain.LibraryException;
import dev.workshop.library.domain.Loan;
import dev.workshop.library.domain.MemberId;

/** Translates one text command into one use case call. */
public class LibraryCli {

  static final String USAGE = "Usage: borrow <book> <member> | return <book>";

  private final BorrowBookUseCase borrowBook;
  private final ReturnBookUseCase returnBook;

  public LibraryCli(BorrowBookUseCase borrowBook, ReturnBookUseCase returnBook) {
    this.borrowBook = borrowBook;
    this.returnBook = returnBook;
  }

  public String handle(String line) {
    String[] words = line.trim().split("\\s+");
    try {
      if (words.length == 3 && "borrow".equals(words[0])) {
        return borrow(words[1], words[2]);
      }
      if (words.length == 2 && "return".equals(words[0])) {
        return giveBack(words[1]);
      }
      return USAGE;
    } catch (LibraryException e) {
      return "Error: " + e.getMessage();
    }
  }

  private String borrow(String book, String member) {
    Loan loan = borrowBook.borrow(new BookId(book), new MemberId(member));
    return "Book " + book + " is due on " + loan.dueDate();
  }

  private String giveBack(String book) {
    returnBook.returnBook(new BookId(book));
    return "Book " + book + " returned";
  }
}
