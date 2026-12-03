package dev.workshop.library.domain;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** The late fee rule for one loan. Amounts are long euro cents. */
public final class LateFee {

  static final long FIRST_DAYS_RATE_CENTS = 50;
  static final long LATER_DAYS_RATE_CENTS = 100;
  static final long FIRST_DAYS = 7;
  static final long MAX_FEE_CENTS = 2000;

  private LateFee() {}

  /**
   * The late fee in euro cents on {@code today} for a loan due on {@code dueDate}. Staff members
   * pay no late fee.
   */
  public static long cents(LocalDate dueDate, LocalDate today, boolean staff) {
    if (staff) {
      return 0;
    }
    long lateDays = Math.max(0, ChronoUnit.DAYS.between(dueDate, today));
    long firstDays = Math.min(lateDays, FIRST_DAYS);
    long laterDays = lateDays - firstDays;
    long fee = firstDays * FIRST_DAYS_RATE_CENTS + laterDays * LATER_DAYS_RATE_CENTS;
    return Math.min(fee, MAX_FEE_CENTS);
  }
}
