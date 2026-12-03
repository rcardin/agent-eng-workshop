# Library loans

A small Java 25 service for book loans. No frameworks. The code base is in the middle of a
migration: some classes are legacy, and new code follows a different style.

Read @docs/domain.md before you write a business rule. The class diagram is in the file
`docs/architecture.puml`: read it before you add a class.

## Target architecture, for all new code

Hexagonal. Dependencies point inward: adapter → application → domain.

- `domain`: the business rules. Immutable records and enums, pure functions. No dependency
  outside `java.*`. No setters.
- `application.port.in`: one use case interface for each operation.
- `application.port.out`: what the application needs from the outside world. When a rule needs
  data from outside, add a port here and implement it in an adapter.
- `application.service`: orchestration only. A rule belongs in the domain.
- `adapter.in.cli`, `adapter.out.memory`: adapters translate, they do not decide.
- `Main`: the only class that wires adapters.

## Legacy: do not copy it, do not extend it

- `Loan` is mutable and has setters.
- `LoanService.borrow` holds business rules and calls the static `MemberDirectory`.
- `LibraryCli.status` computes late days in the adapter.
- `Today` is a global, mutable clock.

A feature task does not refactor legacy code. It adds new code in the target style and changes
legacy code only where it must connect to it.

## Conventions for new code

- Dates: a domain function takes `LocalDate today` as a parameter. A service gets the date from
  an injected `java.time.Clock`. No new use of `Today`.
- Money: a `long` number of euro cents. Never `double` or `float`.
- A rule violation throws a subclass of `LibraryException` with a message for the user.
- Tests use JUnit 5 and AssertJ. A test name states the rule, for example
  `aSundayIsNotALateDay`. For each limit in a rule, test the value on the limit and the value
  next to it.

## Commands

- `mvn -q test` runs the tests.
