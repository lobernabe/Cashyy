# Cashyy

Cashyy is a personal expense tracker that helps users record and understand their everyday spending. Users can add expenses manually or scan a receipt photo, review the extracted information, organize expenses by category, and view their saved expense history.

## Vision Statement

The vision of Cashyy is to give budget-conscious users a simple way to keep track of their everyday expenses. Cashyy is designed for students and other users who want to understand their spending without maintaining spreadsheets or connecting a bank account.

[Read the Vision Statement](docs/VISION_STATEMENT.md)

## Team Agreement

The project follows a shared team agreement covering branches, merge requests, code reviews, testing, and the definition of done.

[View the Team Agreement](CONTRIBUTING.md)

## Project Materials

- [Architecture Overview](docs/ARCHITECTURE.md)
- [Coding Standards](docs/CODING_STANDARDS.md)
- `Vision Statement`
- `Contributing and Team Agreement`

## Architecture

Cashyy follows a layered architecture that separates the user interface, application rules, domain objects, and storage.

- **Presentation Layer**: Handles Android screens, navigation, user input, and messages shown to the user.
- **Business Layer**: Handles expense creation, validation, receipt text extraction, and coordination with persistence.
- **Objects Layer**: Represents the main domain data through `Expense` and `ExpenseCategory`.
- **Persistence Layer**: Defines the expense storage interface and provides the current in-memory persistence stub.
- **Application Layer**: Provides the command-line entry point used by the non-Android expense flow.

For more details, see the
[Architecture Overview](docs/ARCHITECTURE.md), including the package structure diagram.

## Current Features

- Add expenses manually.
- Select an expense category.
- Choose a purchase date.
- Add optional notes to an expense.
- Scan receipt images using Google ML Kit text recognition.
- Extract the receipt total and purchase date.
- Review and confirm receipt information before saving.
- View all recorded expenses.
- View the details of an individual expense.
- Edit existing expenses.
- Delete expenses.
- Display the total amount spent.
- Show clear messages when input is invalid or an operation succeeds.

## Testing

Cashyy includes tests for the project objects and business logic, as well as Android instrumentation tests for supported user interface flows.

Useful Gradle commands include:

```text
./gradlew test
./gradlew connectedAndroidTest
```

On Windows, the equivalent commands are:

```text
.\gradlew.bat test
.\gradlew.bat connectedAndroidTest
```

## Dependencies

The main tools and libraries used by Cashyy are:

### Android and build tools

- **Android SDK:** Minimum SDK 24
- **Compile SDK:** 37
- **Target SDK:** 37
- **Java:** Java 11
- **Build system:** Gradle with the Android Gradle Plugin

### Android libraries

- **AndroidX Activity:** Supports Android activity behavior.
- **AndroidX AppCompat:** Provides compatibility support for Android UI.
- **ConstraintLayout:** Supports the structure of application layouts.
- **Material Components:** Provides Material Design UI components.

### Receipt scanning

- **Google ML Kit Text Recognition:** Recognizes text from receipt images.
- **Google Play Services Tasks:** Supports asynchronous receipt-processing results.

### Testing libraries

- **JUnit:** Used for unit tests.
- **AndroidX JUnit:** Supports Android instrumentation tests.
- **Espresso:** Supports Android user interface tests.

## How to Run

1. Clone the repository:

```text
git clone https://code.cs.umanitoba.ca/3350/comp3350-fall2026/a03-g02-cashyy
```

2. Open the project in Android Studio.
3. Allow Android Studio to sync the Gradle files.
4. Create or select an Android emulator, or connect an Android device.
5. Build and run the application.

The project can also be built from the command line:

```text
.\gradlew.bat build
```

## Main Screens

- **MainActivity**: The home screen and starting point for the application.
- **AddManualExpenseActivity**: The form for entering an expense manually.
- **ScanReceiptActivity**: The screen for selecting a receipt image and extracting receipt information.
- **ViewExpensesActivity**: The screen for viewing saved expenses and total spending.
- **ViewExpenseDetailsActivity**: The screen for viewing one expense in detail.
- **EditExpenseActivity**: The screen for updating an existing expense.



