package dev.workshop.library.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class MoneyTest {

  @Test
  void anAmountHasTwoDecimalDigitsAndTheCurrencyAfterTheNumber() {
    assertThat(Money.format(1250)).isEqualTo("12.50 EUR");
  }

  @Test
  void zeroIsWrittenWithTwoDecimalDigits() {
    assertThat(Money.format(0)).isEqualTo("0.00 EUR");
  }

  @Test
  void aFewCentsHaveALeadingZero() {
    assertThat(Money.format(5)).isEqualTo("0.05 EUR");
  }

  @Test
  void wholeEurosHaveZeroCents() {
    assertThat(Money.format(2000)).isEqualTo("20.00 EUR");
  }
}
