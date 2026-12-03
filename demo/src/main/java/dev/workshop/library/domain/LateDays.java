package dev.workshop.library.domain;

import java.time.DayOfWeek;
import java.time.LocalDate;

/** A late day is a day after the due date on which the library is open. It is closed on Sunday. */
public final class LateDays {

  private LateDays() {}

  public static long between(LocalDate dueDate, LocalDate today) {
    if (!today.isAfter(dueDate)) {
      return 0;
    }
    return dueDate
        .plusDays(1)
        .datesUntil(today.plusDays(1))
        .filter(day -> day.getDayOfWeek() != DayOfWeek.SUNDAY)
        .count();
  }
}
