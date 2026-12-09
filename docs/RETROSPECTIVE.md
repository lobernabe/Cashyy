# Retrospective

Looking back over the three iterations, our biggest weakness was about where logic lived in the codebase. In iteration 1 a lot of it was in the wrong place or reused across screens. This retrospective covers our weakness, what we changed, and the evidence that it worked. It ends with our velocity across all three iterations.

## Meaningful Weakness

Iteration 1 feedback gave our code implementation a 3.5/5, and nearly every deduction was due to responsibilities being in the wrong place.

- **Wrong ownership.** `Expense` handed out its own IDs from a static counter, which is the store's job (SRP). `ScanReceiptActivity` ran the whole receipt workflow itself and created a `TextExtractor` with `new`, so the workflow couldn't be unit tested and the screen depended on a concrete class (SRP + DIP).
- **Copy-pasted code.** The same 5-catch error block was in three activities, the category spinner setup was in three, and the edge-to-edge boilerplate was in all five. Adding a new error type meant editing every screen.
- **Not following our own standards.** `ManualExpenseService` caught `NullPointerException` instead of null-checking, and all 10 of our custom exceptions had no message, which both went against our own `CODING_STANDARDS.md`.

The most visible symptom was a bug. We stored money as a `double`, so entering a huge amount got silently rounded and displayed as a different number.  Although `getTotalSpent()` summed in `BigDecimal`, it then converted back to `double`, so the precision was lost again.

## Concrete Corrective Actions Taken

We moved the receipt workflow out of the activity and into a `ReceiptService`, which gets created in `CashyyApplication` alongside our other services.

We added a `BaseActivity` to hold the shared screen setup.

We fixed the money problem by switching amounts to `BigDecimal` all the way through instead of converting back to `double`, so large and fractional amounts keep their exact value.

We cleaned up the things that went against our own standards. `ManualExpenseService` now null-checks instead of catching `NullPointerException`, and our custom exceptions carry messages that explain what failed.

We also dealt with the copy-paste error handling. Each package (objects, business, and persistence) now has its own `exception` folder, and the custom exceptions in it extend a parent class for that package.

## Measurable Evidence of Improvement

The most direct evidence is the reduction in duplicated code. The 5-catch error block that was copy-pasted across 3 activities is now down to 0 copies, because each package has its own `exception` folder with a parent exception class and the screens catch that parent type. The edge-to-edge setup that was repeated in 5 activities now lives in 1 place, `BaseActivity`, and our error messages are defined in one place instead of being rebuilt on every screen. Adding a new error type no longer means editing every activity.

Moving logic out of the presentation layer also made it testable. The receipt workflow used to run inside `ScanReceiptActivity` and create its own `TextExtractor` with `new`, so it could not be tested as a whole. It now lives in `ReceiptService`, which is created in `CashyyApplication` alongside our other services. This is reflected in our test suite, which covers validation, receipt parsing, decimal totals, month boundaries, editing, and failure paths. We use Mockito in the category, expense, and insight service tests, and our integration tests cover CRUD, reopening the app, category history, and transaction rollback against SQLite.

Our error handling and money handling are also more reliable. `ManualExpenseService` went from catching `NullPointerException` in 3 places to 0, using plain null checks as our own `CODING_STANDARDS.md` requires, and our custom exceptions went from 0 of 10 carrying a message to all of them, a failure now explains itself. Amounts are stored as `BigDecimal` all the way through instead of being converted back to `double`, which removes the rounding bug from iteration 1. The decimal totals tests in iteration 2 verify that fix directly.

A final measurable improvement is the outside review of our architecture. Our code implementation score went from 3.5/5 (70%) in iteration 1 to 7/7 (100%) in iteration 2. The reviewer described clear presentation, business, objects, persistence, and application layers, low coupling and high cohesion, services receiving their persistence interfaces through constructors, and a SQLite persistence layer that was cleanly injected and isolated. This structure also made iteration 2 calmer on deadline day. Our busiest day was a few days before the due date instead of on it, and very little was left to merge when the deadline arrived.

## Velocity Chart

![Velocity Chart](velocity_chart.png)
