# Cashyy Architecture[](#cashyy-architecture)

## Overview[](#overview)

Cashyy is an Android application for recording, viewing, editing, and
deleting personal expenses. The application is organized into presentation,
business, persistence, objects, application, and exception packages. Each
package has a separate responsibility so that the user interface does not
need to manage business rules or storage details directly.

The presentation layer collects input and displays results. The business
layer validates input and coordinates application operations. The objects
package contains the data shared by the other layers. The persistence layer
stores expenses through an interface and a replaceable implementation.

### Presentation Layer `presentation/`[](#presentation-layer-presentation)

**Responsibility:** Manages the Android user interface, navigation, and user
input. It calls the business layer and displays the results and error
messages to the user.

- `MainActivity.java`: The main screen of the application. It provides
  navigation to the other expense features.

- `AddManualExpenseActivity.java`: Allows users to enter an expense manually,
  including the merchant, amount, date, category, and notes.

- `ScanReceiptActivity.java`: Allows users to select a receipt image and
  creates an expense using information detected from the receipt.

- `ViewExpensesActivity.java`: Displays the expenses that have been added and
  shows the total amount spent.

- `ViewExpenseDetailsActivity.java`: Displays the details of a selected
  expense.

- `EditExpenseActivity.java`: Allows users to update information for an
  existing expense.

- `Messages.java`: Provides consistent success and error messages for
  presentation classes.

- `CLI.java`: Provides a command-line presentation option for the manual
  expense flow. It is used outside of the Android interface.

The XML layouts, menus, drawables, and `AndroidManifest.xml` support the
activities in this package. Presentation classes use `ExpenseDBService`
instead of accessing persistence implementations directly.

### Business Layer `business/`[](#business-layer-business)

**Responsibility:** Contains the rules that define how expenses are created,
validated, stored, and retrieved. This layer coordinates the objects and
persistence layers without being responsible for displaying the Android UI.

- `ManualExpenseService.java`: Converts the strings collected from the
  manual-entry form into an `Expense` object and validates the input.

- `ExpenseDBService.java`: Acts as the main service used by the presentation
  layer. It adds, retrieves, and deletes expenses through the
  `ExpensePersistence` interface.

- `ScanReceiptLogic/TextExtractor.java`: Processes text recognized from a
  receipt and extracts the purchase date and total amount.

- `business/exceptions/`: Contains exceptions for invalid manual-entry and
  receipt-scanning input.

The business layer depends on the domain objects and persistence contract.
It does not need to know which presentation screen requested an operation.

### Persistence Layer `persistence/`[](#persistence-layer-persistence)

**Responsibility:** Manages the storage of expenses. It uses an interface so
that the storage implementation can be replaced without changing the
presentation layer.

- `ExpensePersistence.java`: Defines the storage operations required by the
  application: adding, fetching, and deleting expenses.

- `ExpensePersistenceStub.java`: An in-memory implementation of
  `ExpensePersistence` that stores expenses in an `ArrayList`.

- `persistence/stubs/`: Contains stub implementations used for development
  and testing.

- `persistence/exceptions/`: Contains storage-related exceptions, including
  duplicate-entry and invalid-mode exceptions.

The current implementation uses in-memory storage, so expenses are lost when
the application process is restarted. A future database implementation could
be added behind the existing `ExpensePersistence` interface.

### Application Layer `application/`[](#application-layer-application)

**Responsibility:** Provides application entry points and connects the
application to its presentation flow.

- `Main.java`: The command-line entry point. It starts the `CLI` presentation
  flow for the non-Android version of the application.

The Android version uses `MainActivity` as its launcher activity. The
application entry point is mainly used by the command-line feature and its
tests.

### Objects `objects/`[](#objects-objects)

**Responsibility:** Contains the core data models shared across the
application.

- `Expense.java`: Represents an expense with a merchant name, amount,
  purchase date, category, notes, and identifier.

- `ExpenseCategory.java`: Defines the categories that can be assigned to an
  expense, including food, transportation, shopping, entertainment, bills,
  health, education, and other.

`Expense` checks basic requirements such as a non-negative amount and
non-null date and category. The objects package does not depend on Android
activities or persistence implementations.

### Exceptions `exceptions/`[](#exceptions-exceptions)

**Responsibility:** Contains custom exception classes used to report invalid
input and storage problems.

- `InvalidAmountException.java`: Used when an amount is missing, not numeric,
  or otherwise invalid.

- `InvalidCategoryException.java`: Used when an expense category is invalid.

- `InvalidDateException.java`: Used when a manually entered date is invalid.

- `InvalidMerchantNameException.java`: Used when a merchant name is empty or
  invalid.

- `InvalidNoteException.java`: Used when notes fail the application's input
  rules.

- `EmptyReceiptException.java`: Used when the selected receipt does not
  contain usable text.

- `NoDateFoundException.java`: Used when a receipt date cannot be detected.

- `NoTotalFoundException.java`: Used when a receipt total cannot be detected.

- `InvalidReceiptDateException.java`: Used when a detected receipt date
  cannot be converted into a valid date.

The exception classes allow the business and persistence layers to report
specific problems to the presentation layer instead of silently ignoring
invalid input.

### External Dependencies[](#external-dependencies)

**Responsibility:** Provides libraries used by the Android application and
its tests.

- Android and AndroidX libraries support activities, layouts, navigation, and
  instrumentation tests.

- Google ML Kit text recognition is used by `ScanReceiptActivity` to read
  text from receipt images.

- Google Play Services task support is used to handle the asynchronous result
  of receipt text recognition.

- AndroidX testing and Espresso libraries are used by the feature branches
  for Android UI and instrumentation tests.

## Summary[](#summary)

Cashyy uses a layered architecture where presentation classes handle the
interface, business classes apply application rules, objects represent
expenses, and persistence classes manage storage. Manual entry and receipt
scanning both create `Expense` objects and use `ExpenseDBService`, so the
two features share the same storage path.

The persistence interface separates the rest of the application from the
current in-memory stub. This makes it possible to add a durable database in
the future without making major changes to the presentation or business
layers.

## Package structure[](#package-structure)

The diagram below shows the main packages and classes in Cashyy. Arrows
represent the direction in which the application uses another package or
component. The exception package is shown separately because its classes are
used to report errors from the business and persistence layers to the
presentation layer.

```mermaid
flowchart LR
    subgraph A["Application Layer"]
        appmain["Main"]
    end

    subgraph P["Presentation Layer"]
        presentation["MainActivity<br/>AddManualExpenseActivity<br/>ScanReceiptActivity<br/>ViewExpensesActivity<br/>EditExpenseActivity<br/>CLI"]
    end

    subgraph B["Business Layer"]
        manual["ManualExpenseService"]
        db["ExpenseDBService"]
        extractor["TextExtractor"]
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
