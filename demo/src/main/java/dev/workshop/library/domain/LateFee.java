package dev.workshop.library.domain;

import java.math.BigDecimal;

/** The late fee rule: how much a member pays for the late days of one loan, in EUR. */
public final class LateFee {

  static final int REDUCED_RATE_DAYS = 7;
  static final BigDecimal REDUCED_DAILY_RATE = new BigDecimal("0.50");
  static final BigDecimal FULL_DAILY_RATE = new BigDecimal("1.00");
  static final BigDecimal MAXIMUM_PER_LOAN = new BigDecimal("20.00");

  private LateFee() {}

  /** Returns the fee for a loan that is {@code lateDays} days late (zero or negative: no fee). */
  public static BigDecimal forLateDays(long lateDays) {
    if (lateDays <= 0) {
      return BigDecimal.ZERO.setScale(2);
    }
    long reducedDays = Math.min(lateDays, REDUCED_RATE_DAYS);
    long fullDays = lateDays - reducedDays;
    BigDecimal fee =
        REDUCED_DAILY_RATE
            .multiply(BigDecimal.valueOf(reducedDays))
            .add(FULL_DAILY_RATE.multiply(BigDecimal.valueOf(fullDays)));
    return fee.min(MAXIMUM_PER_LOAN);
  }
}
