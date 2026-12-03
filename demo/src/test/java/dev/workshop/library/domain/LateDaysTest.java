package dev.workshop.library.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class LateDaysTest {

  private static final LocalDate MONDAY = LocalDate.of(2030, 3, 18);
  private static final LocalDate FRIDAY = LocalDate.of(2030, 3, 22);

  @Test
  void theDueDateIsNotALateDay() {
    assertThat(LateDays.between(MONDAY, MONDAY)).isZero();
  }

  @Test
  void aDayBeforeTheDueDateIsNotALateDay() {
    assertThat(LateDays.between(MONDAY, MONDAY.minusDays(1))).isZero();
  }

  @Test
  void theDayAfterTheDueDateIsALateDay() {
    assertThat(LateDays.between(MONDAY, MONDAY.plusDays(1))).isEqualTo(1);
  }

  @Test
  void aSundayIsNotALateDay() {
    LocalDate saturday = FRIDAY.plusDays(1);
    LocalDate sunday = FRIDAY.plusDays(2);

    assertThat(LateDays.between(FRIDAY, saturday)).isEqualTo(1);
    assertThat(LateDays.between(FRIDAY, sunday)).isEqualTo(1);
  }

  @Test
  void aLoanDueOnFridayAndBackOnMondayIsTwoDaysLate() {
    assertThat(LateDays.between(FRIDAY, FRIDAY.plusDays(3))).isEqualTo(2);
  }

  @Test
  void aFullWeekHasSixLateDays() {
    assertThat(LateDays.between(MONDAY, MONDAY.plusWeeks(1))).isEqualTo(6);
  }
}
