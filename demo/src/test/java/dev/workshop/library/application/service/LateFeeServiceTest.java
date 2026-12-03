package dev.workshop.library.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.workshop.library.application.port.out.LoanRepository;
import dev.workshop.library.domain.BookId;
import dev.workshop.library.domain.Loan;
import dev.workshop.library.domain.LoanNotFoundException;
import dev.workshop.library.domain.MemberCategory;
import dev.workshop.library.domain.MemberId;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class LateFeeServiceTest {

  private static final BookId BOOK = new BookId("B1");
  private static final MemberId ALICE = new MemberId("alice");
  private static final MemberId BOB = new MemberId("bob");

  /** A Monday. */
  private static final LocalDate DUE = LocalDate.of(2030, 3, 4);

  private final Map<BookId, Loan> openLoans = new HashMap<>();
  private final LoanRepository loans =
      new LoanRepository() {
        @Override
        public Optional<Loan> findOpenByBook(BookId bookId) {
          return Optional.ofNullable(openLoans.get(bookId));
        }

        @Override
        public void save(Loan loan) {
          openLoans.put(loan.getBookId(), loan);
        }
      };

  private static Clock on(LocalDate day) {
    return Clock.fixed(day.atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
  }

  private LateFeeService serviceOn(LocalDate today) {
    return new LateFeeService(
        loans,
        member -> BOB.equals(member) ? MemberCategory.STAFF : MemberCategory.STUDENT,
        on(today));
  }

  private void lend(MemberId member) {
    Loan loan = new Loan();
    loan.setBookId(BOOK);
    loan.setMemberId(member);
    loan.setDueDate(DUE);
    loans.save(loan);
  }

  @Test
  void theFeeIsComputedForTheMemberOfTheLoanAtTheDateOfTheClock() {
    lend(ALICE);

    assertThat(serviceOn(DUE.plusDays(3)).lateFeeInCents(BOOK)).isEqualTo(150);
  }

  @Test
  void theFeeUsesTheCategoryOfTheMember() {
    lend(BOB);

    assertThat(serviceOn(DUE.plusDays(3)).lateFeeInCents(BOOK)).isZero();
  }

  @Test
  void aBookThatIsNotOnLoanHasNoFee() {
    assertThatThrownBy(() -> serviceOn(DUE).lateFeeInCents(BOOK))
        .isInstanceOf(LoanNotFoundException.class)
        .hasMessage("Book B1 is not on loan");
  }
}
