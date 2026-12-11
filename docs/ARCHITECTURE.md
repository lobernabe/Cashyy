# Cashyy architecture

## Overview

Cashyy is an Android application for tracking personal expenses. Users enter expenses manually or scan receipts, organize expenses by category, and review their spending.

Cashyy uses an n-tier architecture with three layers and a shared objects package.

- The presentation layer collects input, calls the business services, and displays results.
- The business layer applies application rules and uses persistence interfaces to read and write records.
- The persistence layer implements those interfaces and stores data in SQLite.
- The objects package contains the models shared by the three layers.

`CashyyApplication` connects the services to their storage implementations at startup.

### Presentation Layer `presentation/`

This layer manages Android screens, navigation, and user input. The activities call `ExpenseService`, `CategoryService`, `ReceiptService`, `InsightService`, and `BudgetService` for expense operations, category management, receipt parsing, spending summaries, and monthly budgets.

- `MainActivity.java` launches the expense list and installs the sample receipt images on supported devices.
- `AddManualExpenseActivity.java` collects the merchant, amount, date, category, and optional notes, then builds an expense to save.
- `ScanReceiptActivity.java` accepts a selected or dropped image and uses ML Kit to recognize its text. The user reviews the detected date and total and completes the expense before saving an app-private copy of the receipt.
- `ViewExpensesActivity.java` is the home screen. It shows saved expenses and their total, with category and inclusive date filters. Selecting a row reveals the view, edit, and delete actions.
- `ViewExpenseDetailsActivity.java` shows the selected expense and opens its receipt image when available.
- `EditExpenseActivity.java` fills the form from a saved expense and submits a replacement with the same ID.
- `ViewInsightsActivity.java` compares current and previous calendar-month totals overall and by active category, shows this month’s purchases by category, and lets users set overall and category budgets. It refreshes when opened or resumed.
- `BaseActivity.java` provides shared edge-to-edge layout setup for the activities.

The `presentation/helpers/` package contains code shared across screens.

- `CategoryHelper.java` handles add, rename, and delete dialogs. `CategorySpinner.java` displays category names and restores selections by ID when choices are refreshed.
- `DatePicker.java` opens the calendar picker and writes the selected date to the form.
- `ExpenseFilterHelper.java` presents the date and category filters and calls `ExpenseService` to retrieve matching purchases.
- `BudgetDialogHelper.java` handles budget input and removal dialogs. `InsightsCategoryCardFactory.java` renders spending and budget details for each category.
- `KeyboardViewHelper.java` applies keyboard insets where scrollable forms need additional space.
- `Messages.java` displays confirmations and maps failures to messages in the string resources.
- `ReceiptOcrAdapter.java` converts ML Kit results into `ReceiptWord` objects for `ReceiptService`.
- `ReceiptImages.java` copies a selected image to app-private storage and removes the app's copy when its expense is deleted.
- `ReceiptPhotoInstaller.java` makes the bundled sample images available in the device photo picker on Android 10 and later.

XML layouts, strings, and drawables live under `app/src/main/res/`. `AndroidManifest.xml` registers `CashyyApplication` and the activities.

### Business Layer `business/`

The business layer applies expense and category rules and coordinates storage through the persistence interfaces. It also extracts the values needed for receipt review.

- `ExpenseService.java` adds, retrieves, updates, and deletes expenses through `ExpensePersistence`. It filters by stable category ID or purchase date and calculates the total using the same list displayed on screen.
- `InsightService.java` reads expenses through `ExpenseService` and the current category list through `CategoryService`. It uses an injected clock to compare calendar months and groups exact decimal totals by category ID.
- `BudgetService.java` uses `BudgetPersistence` to retrieve and update monthly budgets. It uses the same `CurrencyAmount` validation as expense entry before applying allocation rules. Category budgets require an overall budget, and their sum must stay within that limit.
- `CategoryService.java` manages categories through `CategoryPersistence`. It detects duplicate names regardless of case or surrounding spaces while preserving the saved display label. Storage identifies each category by ID.
- `receipts/ReceiptService.java` coordinates receipt parsing and returns the detected total and purchase date to the review form.
- `receipts/ReceiptTextAssembler.java` arranges recognized words into lines. `receipts/TextExtractor.java` extracts the total and date from the assembled text.
- `receipts/ReceiptWord.java` holds recognized text and its position as a plain Java value.

### Persistence Layer `persistence/`

The persistence layer stores expenses, categories, and budgets. Services receive implementations through their constructors, so the application can use SQLite and tests can supply mocks or isolated stores.

- `ExpensePersistence.java` and `CategoryPersistence.java` define the operations for adding, fetching, updating, and deleting records.
- `sqlite/ExpensePersistenceSQLite.java` reads and writes expense rows by ID. Amounts use exact decimal text in SQLite and `BigDecimal` in Java. Editing an expense preserves its saved receipt reference.
- `sqlite/CategoryPersistenceSQLite.java` reads and writes categories by ID. Expense rows store the category ID and a copy of its label. A rename updates the linked labels in the same transaction. A delete preserves those labels and releases the deleted category’s budget allocations in the same transaction.
- `BudgetPersistence.java` defines the monthly budget contract. `sqlite/BudgetPersistenceSQLite.java` stores decimal amounts as text, using month and category ID as the key. The store uses a reserved category ID for the overall budget.
- `CashyySQL.java` defines the `expenses`, `categories`, and `budgets` tables.
- `defaults/DefaultCategories.java` and `defaults/DefaultExpenses.java` provide the initial category choices and three sample expenses for SQLite and the in-memory stores.
- The three adapters in `stubs/` implement the same interfaces with in-memory collections for local development and legacy fixtures.

### Application Setup

- `application/CashyyApplication.java` constructs the services and connects all three stores to the same SQLite database helper. The `USE_FAKE_PERSISTENCE` flag selects the in-memory expense, category, and budget adapters for local development.
- `persistence/sqlite/CashyyDatabaseFactory.java` configures the helper for `cashyy.db`. New installs create all tables and seed categories and sample expenses. A schema upgrade drops and recreates the tables.

### Objects `objects/`

The objects package holds the models passed between layers. The `Expense` and `Category` builders validate values as they are supplied. New records start with ID zero and receive an ID when inserted. Edits use `toBuilder()` to make a replacement with the same ID.

- `Expense.java` holds the merchant, amount, purchase date, category, notes, optional receipt reference, and ID. Its builder parses the amount and ISO date from text. The receipt reference is stored as text and opened as an Android URI in the presentation layer.
- `Category.java` holds a category name and ID. Seeded and user-created categories use the same model and can both be edited or deleted.
- `SpendingSummary.java` holds the monthly totals, category totals, and category percentage changes for the Insights screen.

### Exceptions

Each package defines the failures it can identify. The presentation layer chooses the user-facing message from string resources.

- `objects/exceptions/` contains `InvalidExpenseException` and its specific exceptions for invalid amounts, categories, category names, dates, merchants, and notes.
- `business/exceptions/` contains `CategoryAlreadyExistsException` and the receipt exceptions `EmptyReceiptException`, `NoDateFoundException`, `NoTotalFoundException`, and `InvalidReceiptDateException`.
- `persistence/exceptions/` contains `DuplicateEntryException` for duplicate record IDs and `StorageException` for failed storage operations.

### External Dependencies

- AndroidX, AppCompat, ConstraintLayout, and Material Components support the activities, layouts, and dialogs.
- AndroidX SQLite provides the database helper and SQL access.
- ML Kit recognizes text from receipt images. Google Play Services Tasks handles its asynchronous result.
- JUnit 4 and Mockito support JVM tests in `app/src/test/`. `AllTests` groups the JVM tests for the IDE, and Gradle runs the individual test classes directly.
- AndroidX Test and Espresso support the tests in `app/src/androidTest/`. `TestRunner` starts `TestApplication` with in-memory SQLite. `HomeScreenTestFixture` resets that database and launches Home for screen tests.

## Package structure

```mermaid
flowchart LR
    subgraph A["Application Setup"]
        app["CashyyApplication"]
    end

    subgraph P["Presentation Layer"]
        screens["Activities<br/>BaseActivity and UI helpers"]
    end

    subgraph B["Business Layer"]
        expenses["ExpenseService"]
        insights["InsightService"]
        budgets["BudgetService"]
        categories["CategoryService"]
        receipts["ReceiptService<br/>Receipt parsing classes"]
    end

    subgraph D["Domain Objects"]
        objects["Expense<br/>Category<br/>SpendingSummary"]
    end

    subgraph S["Persistence Layer"]
        expenseContract["ExpensePersistence"]
        categoryContract["CategoryPersistence"]
        budgetContract["BudgetPersistence"]
        expenseStore["ExpensePersistenceSQLite"]
        categoryStore["CategoryPersistenceSQLite"]
        budgetStore["BudgetPersistenceSQLite"]
        factory["CashyyDatabaseFactory"]
        stubs["In-memory stubs"]
        database[("cashyy.db")]
    end

    app --> expenses
    app --> insights
    app --> budgets
    app --> categories
    app --> receipts
    app --> factory
    app --> stubs
    screens --> expenses
    screens --> insights
    screens --> budgets
    screens --> categories
    screens --> receipts
    screens --> objects
    insights --> expenses
    insights --> categories
    insights --> objects
    expenses --> objects
    categories --> objects
    expenses --> expenseContract
    categories --> categoryContract
    budgets --> budgetContract
    expenseStore -. implements .-> expenseContract
    categoryStore -. implements .-> categoryContract
    budgetStore -. implements .-> budgetContract
    stubs -. implement .-> expenseContract
    stubs -. implement .-> categoryContract
    stubs -. implement .-> budgetContract
    factory --> database
    expenseStore --> database
    categoryStore --> database
    budgetStore --> database
```
