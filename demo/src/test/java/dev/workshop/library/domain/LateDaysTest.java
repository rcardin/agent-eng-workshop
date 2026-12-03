package dev.workshop.library.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class LateDaysTest {

  private static final LocalDate FRIDAY = LocalDate.of(2030, 3, 1);
  private static final LocalDate SATURDAY = FRIDAY.plusDays(1);
  private static final LocalDate SUNDAY = FRIDAY.plusDays(2);
  private static final LocalDate MONDAY = FRIDAY.plusDays(3);

  @Test
  void aLoanReturnedBeforeTheDueDateHasNoLateDay() {
    assertThat(LateDays.between(SATURDAY, FRIDAY)).isZero();
  }

  @Test
  void aLoanReturnedOnTheDueDateHasNoLateDay() {
    assertThat(LateDays.between(FRIDAY, FRIDAY)).isZero();
  }

  @Test
  void theDayAfterTheDueDateIsALateDay() {
    assertThat(LateDays.between(FRIDAY, SATURDAY)).isEqualTo(1);
  }

  @Test
  void aSundayIsNotALateDay() {
    assertThat(LateDays.between(SATURDAY, SUNDAY)).isZero();
  }

  @Test
  void aLoanDueOnFridayAndReturnedOnMondayIsTwoDaysLate() {
    assertThat(LateDays.between(FRIDAY, MONDAY)).isEqualTo(2);
  }

  @Test
  void everyOpenDayOfAWeekIsALateDay() {
    assertThat(LateDays.between(FRIDAY, FRIDAY.plusDays(7))).isEqualTo(6);
  }
}
