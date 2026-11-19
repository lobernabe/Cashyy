# Cashyy

Cashyy is an Android expense tracker. Users can add expenses manually or scan a receipt photo, review the extracted information, assign a category, and view their expense history and total spending.

## Vision Statement

The vision of Cashyy is to give budget-conscious users a simple way to keep track of their everyday expenses. Cashyy is designed for students and other users who want to understand their spending without maintaining spreadsheets or connecting a bank account.

[Read our Vision Statement](docs/VISION_STATEMENT.md)

## Team Agreement

The project follows a shared team agreement covering branches, merge requests, code reviews, testing, and the definition of done.

[View the Team Agreement](CONTRIBUTING.md)

## Architecture

Cashyy follows a layered architecture that separates the user interface, application rules, domain objects, and storage.

For more details, see the [Architecture Overview](docs/ARCHITECTURE.md), including the package structure diagram.

## Current Features

- Add expenses manually.
- Select an expense category.
- Choose a purchase date.
- Add optional notes to an expense.
- Select a receipt image or drag one onto the receipt preview, and read it using Google ML Kit text recognition.
- Extract the receipt total and purchase date.
- Review and confirm receipt information before saving.
- View all recorded expenses.
- View the details of an individual expense.
- Edit existing expenses.
- Delete expenses.
- Display the total amount spent.
- Show clear messages when input is invalid or an operation succeeds.

## How to Run

### Android Studio

1. Clone the repository and enter its directory:

    ```sh
    git clone https://code.cs.umanitoba.ca/3350/comp3350-fall2026/a03-g02-cashyy
    cd a03-g02-cashyy
    ```

2. Open the repository root in Android Studio and install Android SDK Platform 37 through the SDK Manager.
3. Allow Gradle to sync. Android Studio records the SDK location in the local, untracked `local.properties` file.
4. Start an emulator running API 26 or newer, or connect an Android device with USB debugging enabled.
5. Select the `app` run configuration and click **Run**.

### Command Line

Run these commands from the repository root after configuring the Android SDK through Android Studio or the `ANDROID_HOME` environment variable.

On macOS or Linux:

```sh
./gradlew assembleDebug
./gradlew installDebug
```

On Windows PowerShell:

```powershell
.\gradlew.bat assembleDebug
.\gradlew.bat installDebug
```

`assembleDebug` creates `app/build/outputs/apk/debug/app-debug.apk`. `installDebug` requires a running emulator or connected device; after installation, open **Cashyy** from the device's app launcher.

### Trying out the App

From the home screen, choose manual entry, receipt scanning, or the expense list. In the list, tap an expense row to reveal its **View** button and enable editing and deletion. Returning from an edit refreshes the list and spending total.

Sample receipt images are in [docs/test-data](docs/test-data).

## Automated Testing

The automated tests use **JUnit 4.13.2** and live in `app/src/test/java/`. They cover expense validation and editing, storage operations, service behavior and spending totals, receipt text assembly, and receipt total and date parsing. They run on the JVM without a device or emulator. This iteration includes unit tests only.

On macOS or Linux:

```sh
./gradlew testDebugUnitTest
```

On Windows PowerShell:

```powershell
.\gradlew.bat testDebugUnitTest
```

To run all six test classes together in Android Studio, open [AllTests.java](app/src/test/java/ca/umanitoba/comp3350/cashyy/AllTests.java) and run it with the IDE's JUnit runner. Gradle discovers the test classes directly and excludes `AllTests` to avoid running them twice.

For unit tests, Android lint, and a debug APK together, run:

```sh
./gradlew check assembleDebug
```

On Windows, use `.\gradlew.bat check assembleDebug`. The lint report is written to `app/build/reports/lint-results-debug.html`.

## Dependencies

- **AndroidX Activity and AppCompat:** Activity behavior and Android UI support.
- **ConstraintLayout and Material Components:** Layouts and UI components.
- **Google ML Kit Text Recognition:** Bundled, on-device receipt text recognition.
- **Google Play Services Tasks:** For asynchronous recognition results.
- **JUnit:** Local unit tests.
- **Mockito:** Persistence interaction checks in local unit tests.

Dependency versions are defined in [gradle/libs.versions.toml](gradle/libs.versions.toml).

## Main Screens

- **MainActivity**: The home screen and starting point for the application.
- **AddManualExpenseActivity**: The form for entering an expense manually.
- **ScanReceiptActivity**: The screen for selecting a receipt image and extracting receipt information.
- **ViewExpensesActivity**: The screen for viewing saved expenses and total spending.
- **ViewExpenseDetailsActivity**: The screen for viewing one expense in detail.
- **EditExpenseActivity**: The screen for updating an existing expense.
