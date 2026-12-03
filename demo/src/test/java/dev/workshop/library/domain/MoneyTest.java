package dev.workshop.library.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class MoneyTest {

  @Test
  void theTextFormHasTwoDecimalDigitsAndTheCurrencyAfterTheNumber() {
    assertThat(Money.ofCents(1250).toText()).isEqualTo("12.50 EUR");
    assertThat(Money.ofCents(2000).toText()).isEqualTo("20.00 EUR");
    assertThat(Money.ofCents(5).toText()).isEqualTo("0.05 EUR");
    assertThat(Money.ZERO.toText()).isEqualTo("0.00 EUR");
    assertThat(Money.ofCents(-150).toText()).isEqualTo("-1.50 EUR");
  }

  @Test
  void amountsAddAndMultiplyInWholeCents() {
    assertThat(Money.ofCents(50).times(3).plus(Money.ofCents(100))).isEqualTo(Money.ofCents(250));
  }

  @Test
  void theMinimumIsTheSmallerAmount() {
    assertThat(Money.ofCents(1999).min(Money.ofCents(2000))).isEqualTo(Money.ofCents(1999));
    assertThat(Money.ofCents(2001).min(Money.ofCents(2000))).isEqualTo(Money.ofCents(2000));
  }
}
