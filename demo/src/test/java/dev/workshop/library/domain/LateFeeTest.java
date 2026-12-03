package dev.workshop.library.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.DayOfWeek;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class LateFeeTest {

  /** A Monday. From here, every 7 calendar days hold 6 late days. */
  private static final LocalDate DUE = LocalDate.of(2030, 3, 4);

  private static long studentFee(LocalDate returnedOn) {
    return LateFee.inCents(MemberCategory.STUDENT, DUE, returnedOn);
  }

  /** The date on which a loan due on {@link #DUE} has the given number of late days. */
  private static LocalDate afterLateDays(int lateDays) {
    LocalDate day = DUE;
    for (int counted = 0; counted < lateDays; ) {
      day = day.plusDays(1);
      if (day.getDayOfWeek() != DayOfWeek.SUNDAY) {
        counted++;
      }
    }
    return day;
  }

  @Test
  void aLoanWithNoLateDayHasNoFee() {
    assertThat(studentFee(afterLateDays(0))).isZero();
  }

  @Test
  void eachOfTheFirstLateDaysCostsFiftyCents() {
    assertThat(studentFee(afterLateDays(1))).isEqualTo(50);
  }

  @Test
  void theSeventhLateDayStillCostsFiftyCents() {
    assertThat(studentFee(afterLateDays(7))).isEqualTo(350);
  }

  @Test
  void theEighthLateDayCostsOneEuro() {
    assertThat(studentFee(afterLateDays(8))).isEqualTo(450);
  }

  @Test
  void aFeeBelowTheMaximumIsNotCapped() {
    assertThat(studentFee(afterLateDays(23))).isEqualTo(1950);
  }

  @Test
  void theFeeOfOneLoanIsNeverMoreThanTwentyEuros() {
    assertThat(studentFee(afterLateDays(24))).isEqualTo(2000);
    assertThat(studentFee(afterLateDays(100))).isEqualTo(2000);
  }

  @Test
  void aSundayAddsNoFee() {
    LocalDate saturday = DUE.plusDays(5);
    assertThat(studentFee(saturday.plusDays(1))).isEqualTo(studentFee(saturday));
  }

  @Test
  void staffMembersPayNoLateFee() {
    assertThat(LateFee.inCents(MemberCategory.STAFF, DUE, afterLateDays(10))).isZero();
  }
}
