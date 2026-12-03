package dev.workshop.library.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class LateFeeTest {

  private static final LocalDate MONDAY = LocalDate.of(2030, 3, 18);

  @Test
  void noLateDayCostsNothing() {
    assertThat(LateFee.forLateDays(0)).isEqualTo(Money.ZERO);
  }

  @Test
  void eachOfTheFirstSevenLateDaysCostsFiftyCents() {
    assertThat(LateFee.forLateDays(1)).isEqualTo(Money.ofCents(50));
    assertThat(LateFee.forLateDays(7)).isEqualTo(Money.ofCents(350));
  }

  @Test
  void eachLateDayAfterTheSeventhCostsOneEuro() {
    assertThat(LateFee.forLateDays(8)).isEqualTo(Money.ofCents(450));
    assertThat(LateFee.forLateDays(9)).isEqualTo(Money.ofCents(550));
  }

  @Test
  void theFeeForOneLoanIsNeverMoreThanTwentyEuros() {
    assertThat(LateFee.forLateDays(23)).isEqualTo(Money.ofCents(1950));
    assertThat(LateFee.forLateDays(24)).isEqualTo(Money.ofCents(2000));
    assertThat(LateFee.forLateDays(365)).isEqualTo(Money.ofCents(2000));
  }

  @Test
  void aStudentPaysForTheLateDaysOfTheLoan() {
    // Tue 19 to Tue 26: 8 days, minus Sunday 24 = 7 late days.
    assertThat(LateFee.forLoan(MemberCategory.STUDENT, MONDAY, MONDAY.plusDays(8)))
        .isEqualTo(Money.ofCents(350));
  }

  @Test
  void aSundayIsNotPaidAsALateDay() {
    LocalDate friday = LocalDate.of(2030, 3, 22);

    assertThat(LateFee.forLoan(MemberCategory.STUDENT, friday, friday.plusDays(2)))
        .isEqualTo(Money.ofCents(50));
  }

  @Test
  void aStudentPaysNothingOnTheDueDate() {
    assertThat(LateFee.forLoan(MemberCategory.STUDENT, MONDAY, MONDAY)).isEqualTo(Money.ZERO);
  }

  @Test
  void staffMembersPayNoLateFee() {
    assertThat(LateFee.forLoan(MemberCategory.STAFF, MONDAY, MONDAY.plusDays(1)))
        .isEqualTo(Money.ZERO);
    assertThat(LateFee.forLoan(MemberCategory.STAFF, MONDAY, MONDAY.plusDays(60)))
        .isEqualTo(Money.ZERO);
  }
}
