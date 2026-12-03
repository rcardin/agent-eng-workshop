package dev.workshop.library.application.port.in;

import dev.workshop.library.domain.BookId;
import java.math.BigDecimal;

public interface CalculateLateFeeUseCase {

  /**
   * Returns the late fee in EUR that the member owes today for the open loan of the book.
   *
   * @throws dev.workshop.library.domain.LoanNotFoundException if the book is not on loan
   */
  BigDecimal lateFee(BookId bookId);
}
