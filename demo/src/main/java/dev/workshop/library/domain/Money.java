package dev.workshop.library.domain;

/** An amount of money, as a whole number of euro cents. */
public record Money(long cents) {

  public static final Money ZERO = new Money(0);

  public static Money ofCents(long cents) {
    return new Money(cents);
  }

  public Money plus(Money other) {
    return new Money(Math.addExact(cents, other.cents));
  }

  public Money times(long factor) {
    return new Money(Math.multiplyExact(cents, factor));
  }

  public Money min(Money other) {
    return cents <= other.cents ? this : other;
  }

  /** The text form of the amount, for example {@code 12.50 EUR}. */
  public String toText() {
    String sign = cents < 0 ? "-" : "";
    long abs = Math.abs(cents);
    return "%s%d.%02d EUR".formatted(sign, abs / 100, abs % 100);
  }
}
