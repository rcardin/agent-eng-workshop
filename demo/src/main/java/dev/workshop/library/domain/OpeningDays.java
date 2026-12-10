package dev.workshop.library.domain;

import java.time.DayOfWeek;
import java.time.LocalDate;

/** The days on which the library is open: every day but Sunday. */
public final class OpeningDays {

  /** How many opening days a hold lasts. */
  public static final int HOLD_LENGTH = 3;

  private OpeningDays() {}

  /**
   * The last day of a hold that starts on the given day. The start day does not count; the hold
   * covers the next {@value #HOLD_LENGTH} opening days.
   */
  public static LocalDate lastDayOfHold(LocalDate holdStart) {
    LocalDate day = holdStart;
    int openingDays = 0;
    while (openingDays < HOLD_LENGTH) {
      day = day.plusDays(1);
      if (day.getDayOfWeek() != DayOfWeek.SUNDAY) {
        openingDays++;
      }
    }
    return day;
  }
}
