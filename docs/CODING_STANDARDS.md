# Cashyy Coding Standards

## Purpose

These coding standards describe the conventions our team agreed to use while working on Cashyy. Following the same conventions helps us keep the code readable, makes it easier for teammates to review each other's work, and helps us maintain the project as more features are added.

## General Principles

- We write code that is clear and easy for another team member to understand.
- Each class should have one main responsibility.
- We reuse existing services, objects, and helper methods instead of duplicating logic.
- Android-specific code should stay in the presentation layer whenever possible.
- Input should be validated before it is used or stored.
- Errors should be reported clearly instead of being ignored.
- We avoid adding a dependency unless it is needed for a feature.
- We should preserve existing behavior unless a change is part of the task.

## Java Naming Conventions

- Class, interface, and enum names use `PascalCase`.
    - Examples: `ExpenseService`, `ExpensePersistence`, `Category`.
- Method, parameter, and local variable names use `camelCase`.
    - Examples: `createExpense`, `purchaseDate`, `expenseInputs`.
- Constants use uppercase `SNAKE_CASE`.
    - Example: `MAX_AMOUNT`.
- Names should describe what a class, method, or variable represents.
- Related classes should use consistent naming. For example, we should use one accessor style consistently instead of mixing `getId()` and `getID()`.

## Formatting and Code Structure

- We use four spaces for indentation.
- Opening braces go on the same line as the declaration or control statement.
- Each statement goes on its own line.
- Methods should be short enough that their main purpose is clear.
- Blank lines should separate logically different sections of a class.
- Imports should be organized, and unused imports should be removed.
- Use one return statement per method. Search with a conditional while loop when it should stop upon finding an item; not use break.
- Use Objects.requireNonNull preconditions together at the beginning of a method/constructor, before assignments or other work. Give each check a message that names the required value.
- Fields should be private unless another visibility is necessary.
- `final` should be used for values that should not be reassigned.

Example:

```java
public class ExpenseService {
    private final ExpensePersistence expensePersistence;

    public ExpenseService(ExpensePersistence expensePersistence) {
        Objects.requireNonNull(expensePersistence, "Expense persistence must not be null.");

        this.expensePersistence = expensePersistence;
    }
}
```

## Package Organization

We organize Cashyy into packages based on responsibility:

- `presentation/`: Android activities, command-line presentation, and user-facing messages.
- `business/`: Application rules, services, parsing, and receipt processing.
- `objects/`: Domain models and shared domain values.
- `persistence/`: Storage interfaces and storage implementations.
- `business/exceptions/`: Exceptions related to business and input rules.
- `persistence/exceptions/`: Exceptions related to storage operations.
- `application/`: Application entry points and startup wiring.

New classes should be placed in the package that best matches their responsibility. Presentation classes should use business services instead of accessing persistence implementations directly.

## Layer Responsibilities

### Presentation Layer

- Handle user input, navigation, and display.
- Convert Android events into calls to business services.
- Display success and error feedback to the user.
- Avoid duplicating validation rules in multiple activities.
- Do not access `ExpensePersistenceStub` directly.

### Business Layer

- Apply application rules and validate input.
- Coordinate domain objects and persistence interfaces.
- Keep business logic independent of Android views and layouts where
  possible.
- Use specific exceptions when an input or operation is invalid.

### Objects Layer

- Represent application data and domain values.
- Validate attributes in builder setters. Supply all required values before calling `build()`. The build method and private constructor construct the object from those values.
- Avoid dependencies on activities, layouts, and persistence
  implementations.

### Persistence Layer

- Define storage behavior through interfaces.
- Keep storage-specific details inside persistence implementations.
- Return domain objects instead of exposing storage-specific structures.
- Allow the storage implementation to be replaced without changing the
  presentation layer.

## Exception Handling

- Use specific exception types, such as `InvalidAmountException` or `InvalidDateException`, when the caller needs to respond to a particular problem.
- Catch exceptions at the layer that can handle them meaningfully.
- Convert expected validation failures into clear messages for the user.
- Avoid `catch (Exception)` when a more specific exception type is possible.
- Do not use exceptions as a replacement for ordinary control flow.
- Give exceptions diagnostic messages. Throw domain exceptions directly for expected validation failures. When translating an unexpected storage failure, pass the underlying cause to the exception constructor.
- Presentation maps specific exception types to localized string resources. Do not show `exception.getMessage()` directly to users or introduce Android resource dependencies into business/domain exceptions.
- Catch expected operational failures specifically.
- Do not catch an exception and continue as if the operation succeeded.

## Comments and Javadoc

- Comments should explain decisions, constraints, or logic that is not obvious from the code.
- Comments should not simply repeat what the code already says.
- Preserve method header Javadocs, including helpers and test fixtures. Describe behavior, constraints, or expected outcomes instead of repeating the method name.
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

## Android Resources

- Screen Activities belong in `app/src/main/java/.../presentation/`. Put UI helpers in `presentation/helpers/`.
- Layouts belong in `app/src/main/res/layout/`.
- Reused or user-facing text should be stored in `app/src/main/res/values/strings.xml` so it can be localized later.
- Colors and themes should stay in their corresponding resource files.
- Resource IDs should use descriptive `camelCase` names.
- The Android manifest should contain application configuration and declared components, not application business logic.

## Testing

- Unit tests belong in `app/src/test/`.
- Android instrumentation and UI tests belong in `app/src/androidTest/`.
- Test class names should identify the class or behavior being tested.
- Test methods use `testCondition_WhenTrigger_ThenOutcome`, for example
  `testInvalidAmount_WhenCreatingExpense_ThenRejectsWithoutSaving`. This is the
  test-only exception to the general method naming convention.
- Tests should cover normal behavior, invalid input, and important boundary cases.
- New business logic and domain rules should have corresponding tests, including builder validation.
- Use Mockito for collaborators outside the test boundary, such as persistence in business unit tests. Use real SQLite when testing business-to-storage behavior.
- Tests should be independent and should not rely on execution order.

Before submitting a change, we should run the relevant Gradle tests:

```text
.\gradlew.bat test
.\gradlew.bat connectedAndroidTest
```

## Git and Code Review

Our branching, merge request, review, and definition-of-done requirements are described in the [`Contributing and Team Agreement`](../CONTRIBUTING.md).

In summary:

- Branch from the latest `dev` branch.
- Use one branch per issue or user story.
- Submit changes through a merge request.
- Explain what changed and how the change can be checked.
- Obtain review from a teammate who did not write the code.
- Add tests for new logic.
- Do not merge while required tests fail or review comments remain
  unresolved.

## Definition of Done

A change is ready when:

- The implementation follows these coding standards.
- Related tests have been added or updated.
- Relevant unit and instrumentation tests pass.
- The application builds and runs.
- Documentation is updated when behavior or architecture changes.
- The change has been reviewed according to the team agreement.
