# Domain notes

Facts about the library that the code does not show, or shows badly.

## Glossary

- **Loan**: one book in the hands of one member, with a due date.
- **Member category**: `STUDENT` or `STAFF`. A student loan lasts 14 days. A staff loan lasts 28 days.
- **Late day**: a day after the due date on which the library is open. The library is closed on
  Sunday, so a Sunday is never a late day. A loan that is due on Friday and comes back on the
  next Monday is 2 days late (Saturday and Monday).
- **Late fee**: the money that a member owes for the late days of a loan.

## Rules for all amounts of money

- An amount is a whole number of euro cents.
- The text form has two decimal digits and the currency after the number: `12.50 EUR`.
