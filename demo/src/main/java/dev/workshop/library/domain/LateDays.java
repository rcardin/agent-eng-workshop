package dev.workshop.library.domain;

import java.time.DayOfWeek;
import java.time.LocalDate;

/**
 * A late day is a day after the due date on which the library is open. The library is closed on
 * Sunday, so a Sunday is never a late day.
 */
public final class LateDays {

  private LateDays() {}

  /** The number of late days from the day after {@code dueDate} up to and including {@code today}. */
  public static long between(LocalDate dueDate, LocalDate today) {
    long count = 0;
    for (LocalDate day = dueDate.plusDays(1); !day.isAfter(today); day = day.plusDays(1)) {
      if (day.getDayOfWeek() != DayOfWeek.SUNDAY) {
        count++;
      }
    }
    return count;
  }
}
