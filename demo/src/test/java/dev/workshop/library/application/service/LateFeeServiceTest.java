package dev.workshop.library.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.workshop.library.adapter.out.memory.InMemoryLoanRepository;
import dev.workshop.library.domain.BookId;
import dev.workshop.library.domain.Loan;
import dev.workshop.library.domain.LoanNotFoundException;
import dev.workshop.library.domain.MemberId;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Set;
import org.junit.jupiter.api.Test;

class LateFeeServiceTest {

  private static final BookId BOOK = new BookId("B1");
  private static final MemberId ALICE = new MemberId("alice");
  private static final MemberId BOB = new MemberId("bob");
  private static final LocalDate DUE = LocalDate.of(2030, 3, 18);

  private final InMemoryLoanRepository loans = new InMemoryLoanRepository();
  private final Set<MemberId> staff = Set.of(BOB);

  private LateFeeService serviceOn(LocalDate today) {
    Clock clock = Clock.fixed(today.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);
    return new LateFeeService(loans, staff::contains, clock);
  }

  private void lend(MemberId member, boolean returned) {
    Loan loan = new Loan();
    loan.setBookId(BOOK);
    loan.setMemberId(member);
    loan.setDueDate(DUE);
    loan.setReturned(returned);
    loans.save(loan);
  }

  @Test
  void memberOwesTheLateFeeOfTheOpenLoanToday() {
    lend(ALICE, false);

    assertThat(serviceOn(DUE.plusDays(9)).lateFeeCents(BOOK)).isEqualTo(550);
  }

  @Test
  void staffOwesNothing() {
    lend(BOB, false);

    assertThat(serviceOn(DUE.plusDays(9)).lateFeeCents(BOOK)).isZero();
  }

  @Test
  void noOpenLoan() {
    lend(ALICE, true);

    assertThatThrownBy(() -> serviceOn(DUE).lateFeeCents(BOOK))
        .isInstanceOf(LoanNotFoundException.class)
        .hasMessage("Book B1 is not on loan");
  }
}
