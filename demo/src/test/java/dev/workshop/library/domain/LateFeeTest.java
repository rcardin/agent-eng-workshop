package dev.workshop.library.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LateFeeTest {

  @ParameterizedTest
  @CsvSource({
    "-3, 0.00",
    "0, 0.00",
    "1, 0.50",
    "7, 3.50",
    "8, 4.50",
    "23, 19.50",
    "24, 20.00",
    "25, 20.00",
    "365, 20.00"
  })
  void testFeeForLateDays(long lateDays, String expected) {
    assertThat(LateFee.forLateDays(lateDays)).isEqualTo(new BigDecimal(expected));
  }
}
