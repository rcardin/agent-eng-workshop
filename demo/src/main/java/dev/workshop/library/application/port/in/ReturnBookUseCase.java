package dev.workshop.library.application.port.in;

import dev.workshop.library.domain.BookId;

public interface ReturnBookUseCase {

  void returnBook(BookId bookId);
}
