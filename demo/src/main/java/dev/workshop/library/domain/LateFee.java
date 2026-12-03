package dev.workshop.library.domain;

import java.time.LocalDate;

/**
 * The late fee of a loan: 0.50 EUR for each of the first 7 late days and 1.00 EUR for each late
 * day after that, never more than 20.00 EUR for one loan. Staff members pay no late fee.
 */
public final class LateFee {

  static final long REDUCED_RATE_DAYS = 7;
  static final Money REDUCED_RATE = Money.ofCents(50);
  static final Money FULL_RATE = Money.ofCents(100);
  static final Money MAXIMUM = Money.ofCents(2000);

  private LateFee() {}

  /** The late fee that a member of {@code category} owes on {@code today} for a loan due on {@code dueDate}. */
  public static Money forLoan(MemberCategory category, LocalDate dueDate, LocalDate today) {
    if (category == MemberCategory.STAFF) {
      return Money.ZERO;
    }
    return forLateDays(LateDays.between(dueDate, today));
  }

  /** The late fee for a number of late days, before any exemption for the member category. */
  public static Money forLateDays(long lateDays) {
    long reducedDays = Math.min(lateDays, REDUCED_RATE_DAYS);
    long fullDays = lateDays - reducedDays;
    return REDUCED_RATE.times(reducedDays).plus(FULL_RATE.times(fullDays)).min(MAXIMUM);
  }
}
