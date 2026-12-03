# Domain notes

Facts about the library that the code does not show, or shows badly.

## Glossary

- **Loan**: one book in the hands of one member, with a due date.
- **Member category**: `STUDENT` or `STAFF`. A student loan lasts 14 days. A staff loan lasts 28 days.
- **Late day**: a day after the due date on which the library is open. The library is closed on
  Sunday, so a Sunday is never a late day. A loan that is due on Friday and comes back on the
  next Monday is 2 days late (Saturday and Monday).
- **Late fee**: the money that a member owes for the late days of a loan.
- **Opening day**: a day on which the library is open, every day but Sunday.
- **Reservation**: one member waiting for one book that another member has on loan, or that is
  held. The reservations of a book form one queue, first come, first served, the same for
  students and staff. A member cannot reserve a book that has no open loan and is not held
  (borrow it instead), a book they have on loan themselves, or the same book twice. A member holds at most 3 active reservations
  across all books. A reservation is free and changes nothing on the current loan.
- **Hold**: when a reserved book comes back, it is held for the first member of its queue for 3
  opening days. The return day does not count; the member can borrow the book up to and
  including the 3rd opening day. A book returned on Friday is held Saturday, Monday and Tuesday;
  a book returned on Saturday is held Monday, Tuesday and Wednesday. During the hold only that
  member can borrow the book; the borrow fulfils their reservation and the next member becomes
  first. Other members can still reserve a held book. A book returned with an empty queue is not
  held.
- **Expired hold**: a hold that the member did not claim by its last day. On the next day their
  reservation is gone and the book is held for the next member for the 3 opening days after the
  last day of the expired hold. Several holds can expire in a row; the result depends only on the
  dates. When the queue empties, the book is available to everybody. An expired reservation does
  not count toward the limit of 3, and the member can reserve the book again at the back of the
  queue.
- **Cancelled reservation**: a member can cancel their reservation at any time. A waiting
  reservation is just removed; the order of the others does not change. If the reservation holds
  the book, the hold passes to the next member for the 3 opening days after the cancel date
  (cancelled on Monday: held Tuesday, Wednesday and Thursday). If the queue is now empty, the book
  is available to everybody. A cancelled reservation does not count toward the limit of 3.

## Rules for all amounts of money

- An amount is a whole number of euro cents.
- The text form has two decimal digits and the currency after the number: `12.50 EUR`.
