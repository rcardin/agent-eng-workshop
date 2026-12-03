package dev.workshop.library.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.workshop.library.adapter.out.memory.InMemoryLoanRepository;
import dev.workshop.library.domain.BookId;
import dev.workshop.library.domain.Loan;
import dev.workshop.library.domain.LoanNotFoundException;
import dev.workshop.library.domain.MemberCategory;
import dev.workshop.library.domain.MemberId;
import dev.workshop.library.domain.Money;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class LateFeeServiceTest {

  private static final BookId BOOK = new BookId("B1");
  private static final MemberId ALICE = new MemberId("alice");
  private static final MemberId BOB = new MemberId("bob");
  private static final LocalDate DUE_MONDAY = LocalDate.of(2030, 3, 18);

  private final InMemoryLoanRepository loans = new InMemoryLoanRepository();

  private LateFeeService serviceOn(LocalDate today) {
    Clock clock = Clock.fixed(today.atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
    return new LateFeeService(
        loans,
        member -> BOB.equals(member) ? MemberCategory.STAFF : MemberCategory.STUDENT,
        clock);
  }

  private void lend(MemberId member, LocalDate dueDate) {
    Loan loan = new Loan();
    loan.setBookId(BOOK);
    loan.setMemberId(member);
    loan.setDueDate(dueDate);
    loans.save(loan);
  }

  @Test
  void theFeeIsComputedForTodayFromTheClock() {
    lend(ALICE, DUE_MONDAY);

    assertThat(serviceOn(DUE_MONDAY).lateFeeFor(BOOK)).isEqualTo(Money.ZERO);
    assertThat(serviceOn(DUE_MONDAY.plusDays(1)).lateFeeFor(BOOK)).isEqualTo(Money.ofCents(50));
  }

  @Test
  void theFeeDependsOnTheCategoryOfTheMemberOfTheLoan() {
    lend(BOB, DUE_MONDAY);

    assertThat(serviceOn(DUE_MONDAY.plusDays(10)).lateFeeFor(BOOK)).isEqualTo(Money.ZERO);
  }

  @Test
  void aBookThatIsNotOnLoanHasNoFee() {
    assertThatThrownBy(() -> serviceOn(DUE_MONDAY).lateFeeFor(BOOK))
        .isInstanceOf(LoanNotFoundException.class)
        .hasMessage("Book B1 is not on loan");
  }
}
