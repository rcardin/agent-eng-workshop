package dev.workshop.library.domain;

import java.time.LocalDate;

/** The late fee of one loan, in euro cents. */
public final class LateFee {

  static final long FIRST_DAYS_FEE_CENTS = 50;
  static final long LATER_DAYS_FEE_CENTS = 100;
  static final long FIRST_DAYS = 7;
  static final long MAXIMUM_CENTS = 2000;

  private LateFee() {}

  public static long inCents(MemberCategory category, LocalDate dueDate, LocalDate today) {
    if (category == MemberCategory.STAFF) {
      return 0;
    }
    long lateDays = LateDays.between(dueDate, today);
    long firstDays = Math.min(lateDays, FIRST_DAYS);
    long laterDays = lateDays - firstDays;
    long fee = firstDays * FIRST_DAYS_FEE_CENTS + laterDays * LATER_DAYS_FEE_CENTS;
    return Math.min(fee, MAXIMUM_CENTS);
  }
}
