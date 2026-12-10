package dev.workshop.library.domain;

import java.time.LocalDate;

/** One member waiting for one book, since the date the reservation was made. */
public record Reservation(BookId bookId, MemberId memberId, LocalDate madeOn) {}
