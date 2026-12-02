# Library loans

A small Java 25 service for book loans. Hexagonal architecture, no frameworks.

## Architecture

The diagram is in @docs/architecture.puml. Dependencies point inward: adapter → application → domain.

- `domain`: the business rules. Immutable records. No dependency outside `java.*`.
- `application.port.in`: one use case interface for each operation.
- `application.port.out`: what the application needs from the outside world.
- `application.service`: orchestration only. A rule belongs in the domain.
- `adapter.in.cli`, `adapter.out.memory`: adapters translate, they do not decide.
- `Main`: the only class that wires adapters.

## Conventions

- A rule violation throws a subclass of `LibraryException` with a message for the user.
- Time comes from the injected `Clock`. Do not call `LocalDate.now()` without it.
- Tests use JUnit 5 and AssertJ. A test name states the rule, for example
  `aLoanIsNotOverdueOnItsDueDate`. Test through the public API and test the boundaries.

## Commands

- `mvn -q test` runs the tests.

## Definition of done

`./gate.sh` exits 0. It runs, in order: format, tests and architecture rules, PMD, CRAP
(maximum 8 for each method), mutation testing (100% on `domain` and `application`).

- Fix the cause. Do not change a threshold, a rule, or the gate.
- `mvn -q -Pgate spotless:apply` fixes the format.
- The Git `pre-commit` hook runs the same gate. Do not use `--no-verify`.
