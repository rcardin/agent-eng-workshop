package dev.workshop.library.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LateFeeTest {

  private static final LocalDate DUE = LocalDate.of(2030, 3, 18);

  @ParameterizedTest(name = "{0} late days cost {1} cents")
  @CsvSource({
    "-3, 0",
    "0, 0",
    "1, 50",
    "6, 300",
    "7, 350",
    "8, 450",
    "9, 550",
    "23, 1950",
    "24, 2000",
    "100, 2000"
  })
  void memberPaysForEachLateDay(long lateDays, long expectedCents) {
    assertThat(LateFee.cents(DUE, DUE.plusDays(lateDays), false)).isEqualTo(expectedCents);
  }

  @Test
  void staffPaysNoLateFee() {
    assertThat(LateFee.cents(DUE, DUE.plusDays(10), true)).isZero();
  }
}
