# Cashyy Architecture

## Overview

Cashyy is an Android application for recording, viewing, editing, and deleting personal expenses.

Our application is organized into presentation, business, persistence, and objects packages, with exceptions grouped by responsibility and startup handled by `CashyyApplication`.

Each package has a separate responsibility so that the user interface does not need to manage business rules or storage details directly.

- The presentation layer collects input and displays results.
- The business layer validates input and coordinates application operations.
- The objects package contains the data shared by the other layers.
- The persistence layer stores expenses through an interface and a replaceable implementation.

### Presentation Layer `presentation/`

**Responsibility:** Manages the Android user interface, navigation, and user input. It calls the business layer and displays the results and error messages to the user.

- `MainActivity.java`: The main screen of the application. It provides navigation to the other expense features.

- `AddManualExpenseActivity.java`: Allows users to enter an expense manually, including the merchant, amount, date, category, and notes.

- `ScanReceiptActivity.java`: Allows users to select or drop a receipt image, review the detected amount and date, and complete the expense details before saving.

- `ViewExpensesActivity.java`: Displays the expenses that have been added and shows the total amount spent.

- `ViewExpenseDetailsActivity.java`: Displays the details of a selected expense.

- `EditExpenseActivity.java`: Allows users to update information for an existing expense.

- `Messages.java`: Provides consistent success and error messages for presentation classes.

- `ReceiptOcrAdapter.java`: Converts ML Kit results into receipt words and passes them to `ReceiptTextAssembler`.

The XML layouts, string resources, drawables, and `AndroidManifest.xml` support the activities in this package.

Presentation classes use `ManualExpenseService` and `ExpenseDBService` instead of accessing persistence implementations directly.

### Business Layer `business/`

**Responsibility:** Contains the rules that define how expenses are created, validated, stored, and retrieved. This layer coordinates the objects and persistence layers without being responsible for displaying the Android UI.

- `ManualExpenseService.java`: Parses and validates form input for creating and editing expenses, including reviewed receipt entries.

- `ExpenseDBService.java`: Adds, retrieves, updates, and deletes expenses through `ExpensePersistence`, and calculates total spending.

- `receipts/TextExtractor.java`: Extracts the purchase date and total amount from receipt text.

- `receipts/ReceiptTextAssembler.java`: Arranges recognized words into receipt lines.

- `receipts/ReceiptWord.java`: Holds a recognized word and its image position without depending on Android or ML Kit.

- `business/exceptions/`: Contains exceptions for missing or invalid receipt information.

The business layer depends on the domain objects and persistence contract. It does not need to know which presentation screen requested an operation.

### Persistence Layer `persistence/`

**Responsibility:** Manages the storage of expenses. It uses an interface so that the storage implementation can be replaced without changing the presentation layer.

- `ExpensePersistence.java`: Defines the storage operations required by the application: adding, fetching, updating, and deleting expenses.

- `ExpensePersistenceStub.java`: An in-memory implementation of `ExpensePersistence` that stores expenses in an `ArrayList`. Updates and deletions match expenses by ID, and edits preserve their position in the list.

- `persistence/stubs/`: Contains stub implementations used for development and testing.

- `persistence/exceptions/`: Contains `DuplicateEntryException` for attempts to add an expense with an existing ID.

The current implementation uses in-memory storage, so expenses are lost when the application process is restarted. A future database implementation could be added behind the existing `ExpensePersistence` interface.

### Application Setup

**Responsibility:** Creates the expense store and services shared by the Android screens.

- `CashyyApplication.java`: Creates one `ExpensePersistenceStub`, `ExpenseDBService`, and `ManualExpenseService` for the application process. The store starts with three sample expenses.

Our project uses `MainActivity` as its launcher activity.

### Objects `objects/`

**Responsibility:** Contains the core data models shared across the application.

- `Expense.java`: Represents an immutable expense with a merchant name, amount, purchase date, category, notes, and identifier. Edits create a replacement with the same ID.

- `ExpenseCategory.java`: Defines the categories that can be assigned to an expense, including food, transportation, shopping, entertainment, bills, health, education, and other.

`Expense` requires a nonblank merchant, a finite non-negative amount, and a date, category, and notes. Empty notes are allowed. The objects package does not depend on Android activities or persistence implementations.

### Exceptions

**Responsibility:** Reports invalid input and storage problems through exceptions in `objects/exceptions/`, `business/exceptions/`, and `persistence/exceptions/`. Presentation classes choose user-facing messages from string resources.

- `InvalidAmountException.java`: Used when an amount is missing, not numeric, or otherwise invalid.

- `InvalidCategoryException.java`: Used when an expense category is invalid.

- `InvalidDateException.java`: Used when a manually entered date is invalid.

- `InvalidMerchantNameException.java`: Used when a merchant name is empty or invalid.

- `InvalidNoteException.java`: Used when notes are null.

- `EmptyReceiptException.java`: Used when the selected receipt does not contain usable text.

- `NoDateFoundException.java`: Used when a receipt date cannot be detected.

- `NoTotalFoundException.java`: Used when a receipt total cannot be detected.

- `InvalidReceiptDateException.java`: Used when a detected receipt date cannot be converted into a valid date.

- `DuplicateEntryException.java`: Used when an expense with the same ID is already stored.

### External Dependencies

**Responsibility:** Provides libraries used by the Android application and its tests.

- Android and AndroidX libraries support activities, layouts, and navigation.

- Google ML Kit text recognition is used by `ScanReceiptActivity` to read text from receipt images.

- Google Play Services task support is used to handle the asynchronous result of receipt text recognition.

- JUnit 4 supports the unit tests in `app/src/test/`. `AllTests` groups the six test classes for the IDE runner; Gradle runs them directly.

## Package structure

```mermaid
flowchart LR
    subgraph A["Application Layer"]
        appmain["CashyyApplication"]
    end

    subgraph P["Presentation Layer"]
        presentation["MainActivity<br/>AddManualExpenseActivity<br/>ScanReceiptActivity<br/>ViewExpensesActivity<br/>ViewExpenseDetailsActivity<br/>EditExpenseActivity"]
    end

    subgraph B["Business Layer"]
        manual["ManualExpenseService"]
        db["ExpenseDBService"]
        extractor["TextExtractor<br/>ReceiptTextAssembler<br/>ReceiptWord"]
    end

    subgraph D["Domain Objects"]
        objects["Expense<br/>ExpenseCategory"]
    end

    subgraph S["Persistence Layer"]
        persistence["ExpensePersistence<br/>(interface)"]
        stub["ExpensePersistenceStub<br/>(in-memory)"]
    end

    subgraph E["Supporting Components"]
        exceptions["Business and persistence<br/>exceptions"]
        ocr["Google ML Kit<br/>text recognition"]
    end

    appmain --> presentation
    presentation --> manual
    presentation --> db
    manual --> objects
    db --> objects
    db --> persistence
    persistence --> stub
    extractor --> objects
    presentation --> extractor
    B -.-> exceptions
    presentation -.-> ocr

    classDef layer fill:#e3f2fd,stroke:#1565c0,stroke-width:2px,color:#111;
    classDef component fill:#f3e5f5,stroke:#7b1fa2,color:#111;
    classDef storage fill:#e8f5e9,stroke:#2e7d32,color:#111;
    classDef external fill:#fff8e1,stroke:#f9a825,color:#111;

    class appmain,presentation,manual,db,extractor,objects component;
    class persistence,stub storage;
    class exceptions,ocr external;
```
