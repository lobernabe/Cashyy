# Cashyy Coding Standards[](#cashyy-coding-standards)

## Purpose[](#purpose)

These coding standards describe the conventions our team agreed to use while
working on Cashyy. Following the same conventions helps us keep the code
readable, makes it easier for teammates to review each other's work, and
helps us maintain the project as more features are added.

These standards apply to new code and to existing code that is being
significantly changed. When fixing a small issue, we should avoid making
unrelated changes just to reformat an entire file.

## General Principles[](#general-principles)

- We write code that is clear and easy for another team member to understand.
- Each class should have one main responsibility.
- We reuse existing services, objects, and helper methods instead of
  duplicating logic.
- Android-specific code should stay in the presentation layer whenever
  possible.
- Input should be validated before it is used or stored.
- Errors should be reported clearly instead of being ignored.
- We avoid adding a dependency unless it is needed for a feature.
- We should preserve existing behavior unless a change is part of the task.

## Java Naming Conventions[](#java-naming-conventions)

- Class, interface, and enum names use `PascalCase`.
  - Examples: `ManualExpenseService`, `ExpensePersistence`,
    `ExpenseCategory`.
- Method, parameter, and local variable names use `camelCase`.
  - Examples: `createExpense`, `purchaseDate`, `expenseInputs`.
- Constants use uppercase `SNAKE_CASE`.
  - Example: `MERCHANT_INPUT_OPTION`.
- Names should describe what a class, method, or variable represents.
- Related classes should use consistent naming. For example, we should use
  one accessor style consistently instead of mixing `getId()` and `getID()`.

## Formatting and Code Structure[](#formatting-and-code-structure)

- We use four spaces for indentation.
- Opening braces go on the same line as the declaration or control
  statement.
- Each statement goes on its own line.
- Methods should be short enough that their main purpose is clear.
- Blank lines should separate logically different sections of a class.
- Imports should be organized, and unused imports should be removed.
- Fields should be private unless another visibility is necessary.
- `final` should be used for values that should not be reassigned.

Example:

```java
public class ExpenseDBService {
    private final ExpensePersistence expensePersistence;

    public ExpenseDBService(ExpensePersistence expensePersistence) {
        this.expensePersistence = expensePersistence;
    }
}
```

## Package Organization[](#package-organization)

We organize Cashyy into packages based on responsibility:

- `presentation/`: Android activities, command-line presentation, and
  user-facing messages.
- `business/`: Application rules, services, parsing, and receipt processing.
- `objects/`: Domain models and shared domain values.
- `persistence/`: Storage interfaces and storage implementations.
- `business/exceptions/`: Exceptions related to business and input rules.
- `persistence/exceptions/`: Exceptions related to storage operations.
- `application/`: Application entry points and startup wiring.

New classes should be placed in the package that best matches their
responsibility. Presentation classes should use business services instead of
accessing persistence implementations directly.

## Layer Responsibilities[](#layer-responsibilities)

### Presentation Layer[](#presentation-layer)

- Handle user input, navigation, and display.
- Convert Android events into calls to business services.
- Display success and error feedback to the user.
- Avoid duplicating validation rules in multiple activities.
- Do not access `ExpensePersistenceStub` directly.

### Business Layer[](#business-layer)

- Apply application rules and validate input.
- Coordinate domain objects and persistence interfaces.
- Keep business logic independent of Android views and layouts where
  possible.
- Use specific exceptions when an input or operation is invalid.

### Objects Layer[](#objects-layer)

- Represent application data and domain values.
- Enforce basic object requirements in constructors or appropriate methods.
- Avoid dependencies on activities, layouts, and persistence
  implementations.

### Persistence Layer[](#persistence-layer)

- Define storage behavior through interfaces.
- Keep storage-specific details inside persistence implementations.
- Return domain objects instead of exposing storage-specific structures.
- Allow the storage implementation to be replaced without changing the
  presentation layer.

## Exception Handling[](#exception-handling)

- Use specific exception types, such as `InvalidAmountException` or
  `InvalidDateException`, when the caller needs to respond to a particular
  problem.
- Catch exceptions at the layer that can handle them meaningfully.
- Convert expected validation failures into clear messages for the user.
- Avoid `catch (Exception)` when a more specific exception type is possible.
- Do not use exceptions as a replacement for ordinary control flow.
- Include enough information in an exception message to explain the failure.
- Do not catch an exception and continue as if the operation succeeded.

## Comments and Javadoc[](#comments-and-javadoc)

- Comments should explain decisions, constraints, or logic that is not
  obvious from the code.
- Comments should not simply repeat what the code already says.
- Public classes and methods should have Javadoc when their behavior or
  parameters are not self-explanatory.
- `@param`, `@return`, and `@throws` descriptions should be accurate.
- Temporary debugging comments should be removed before a merge request.
- Comments and Javadoc should be updated when the related code changes.

Example:

```java
/**
 * Creates an expense from the values submitted by the manual-entry form.
 *
 * @param expenseInputs values for merchant, amount, date, category, and notes
 * @return the validated expense
 * @throws InvalidAmountException when the amount is invalid
 */
```

## Android Resources[](#android-resources)

- Activities belong in
  `app/src/main/java/.../presentation/`.
- Layouts belong in `app/src/main/res/layout/`.
- Reused or user-facing text should be stored in
  `app/src/main/res/values/strings.xml` so it can be localized later.
- Colors and themes should stay in their corresponding resource files.
- Resource IDs should use descriptive `camelCase` names.
- The Android manifest should contain application configuration and declared
  components, not application business logic.

## Testing[](#testing)

- Unit tests belong in `app/src/test/`.
- Android instrumentation and UI tests belong in `app/src/androidTest/`.
- Test class names should identify the class or behavior being tested.
- Tests should cover normal behavior, invalid input, and important boundary
  cases.
- New business logic and domain rules should have corresponding tests.
- Tests should be independent and should not rely on execution order.

Before submitting a change, we should run the relevant Gradle tests:

```text
.\gradlew.bat test
.\gradlew.bat connectedAndroidTest
```

## Git and Code Review[](#git-and-code-review)

Our branching, merge request, review, and definition-of-done requirements are
described in the
[`Contributing and Team Agreement`](../CONTRIBUTING.md).

In summary:

- Branch from the latest `dev` branch.
- Use one branch per issue or user story.
- Submit changes through a merge request.
- Explain what changed and how the change can be checked.
- Obtain review from a teammate who did not write the code.
- Add tests for new logic.
- Do not merge while required tests fail or review comments remain
  unresolved.

## Definition of Done[](#definition-of-done)

A change is ready when:

- The implementation follows these coding standards.
- Related tests have been added or updated.
- Relevant unit and instrumentation tests pass.
- The application builds and runs.
- Documentation is updated when behavior or architecture changes.
- The change has been reviewed according to the team agreement.
