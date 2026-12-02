package dev.workshop.library.application.port.in;

import dev.workshop.library.domain.BookId;
import dev.workshop.library.domain.Loan;
import dev.workshop.library.domain.MemberId;

public interface BorrowBookUseCase {

  Loan borrow(BookId bookId, MemberId memberId);
}
