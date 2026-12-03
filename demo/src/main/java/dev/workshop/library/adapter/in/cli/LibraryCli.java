package dev.workshop.library.adapter.in.cli;

import dev.workshop.library.application.port.in.BorrowBookUseCase;
import dev.workshop.library.application.port.in.CalculateLateFeeUseCase;
import dev.workshop.library.application.port.in.FindLoanUseCase;
import dev.workshop.library.application.port.in.ReturnBookUseCase;
import dev.workshop.library.application.service.Today;
import dev.workshop.library.domain.BookId;
import dev.workshop.library.domain.LibraryException;
import dev.workshop.library.domain.Loan;
import dev.workshop.library.domain.MemberId;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

public class LibraryCli {

  static final String USAGE = "Usage: borrow <book> <member> | return <book> | status <book> | fee <book>";

  private final BorrowBookUseCase borrowBook;
  private final ReturnBookUseCase returnBook;
  private final FindLoanUseCase findLoan;
  private final CalculateLateFeeUseCase calculateLateFee;

  public LibraryCli(
      BorrowBookUseCase borrowBook,
      ReturnBookUseCase returnBook,
      FindLoanUseCase findLoan,
      CalculateLateFeeUseCase calculateLateFee) {
    this.borrowBook = borrowBook;
    this.returnBook = returnBook;
    this.findLoan = findLoan;
    this.calculateLateFee = calculateLateFee;
  }

  public String handle(String line) {
    String[] words = line.trim().split("\\s+");
    try {
      if (words.length == 3 && "borrow".equals(words[0])) {
        Loan loan = borrowBook.borrow(new BookId(words[1]), new MemberId(words[2]));
        return "Book " + words[1] + " is due on " + loan.getDueDate();
      }
      if (words.length == 2 && "return".equals(words[0])) {
        returnBook.returnBook(new BookId(words[1]));
        return "Book " + words[1] + " returned";
      }
      if (words.length == 2 && "status".equals(words[0])) {
        return status(words[1]);
      }
      if (words.length == 2 && "fee".equals(words[0])) {
        return "Book " + words[1] + " late fee: "
            + calculateLateFee.lateFee(new BookId(words[1])).toPlainString() + " EUR";
      }
      return USAGE;
    } catch (LibraryException e) {
      return "Error: " + e.getMessage();
    }
  }

  private String status(String book) {
    Optional<Loan> found = findLoan.findOpenLoan(new BookId(book));
    if (found.isEmpty()) {
      return "Book " + book + " is available";
    }
    Loan loan = found.get();
    LocalDate today = Today.get();
    if (today.isAfter(loan.getDueDate())) {
      long days = ChronoUnit.DAYS.between(loan.getDueDate(), today);
      return "Book " + book + " is OVERDUE by " + days + " days";
    }
    return "Book " + book + " is due on " + loan.getDueDate();
  }
}
