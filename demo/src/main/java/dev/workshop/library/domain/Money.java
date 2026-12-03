package dev.workshop.library.domain;

/** The text form of an amount of money: two decimal digits, then the currency. */
public final class Money {

  private static final long CENTS_PER_EURO = 100;

  private Money() {}

  /** Formats a non-negative number of euro cents, for example {@code 12.50 EUR}. */
  public static String format(long cents) {
    return String.format("%d.%02d EUR", cents / CENTS_PER_EURO, cents % CENTS_PER_EURO);
  }
}
