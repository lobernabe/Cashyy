# Cashyy

Cashyy is an Android expense tracker. Users can add expenses manually or scan a receipt photo, assign categories, and review their expense history and monthly spending.

## Final Presentation

Open the [Cashyy showcase](website/index.html) in a browser.

## Vision Statement

The vision of Cashyy is to give budget-conscious users a simple way to keep track of their everyday expenses. Cashyy is designed for students and other users who want to understand their spending without maintaining spreadsheets or connecting a bank account.

[Read our Vision Statement](docs/VISION.md)

## Team Agreement

The project follows a shared team agreement covering branches, merge requests, code reviews, testing, and the definition of done.

[View the Team Agreement](CONTRIBUTING.md)

## Retrospective

[View Project Retrospective](docs/RETROSPECTIVE.md)

## Architecture

Cashyy follows a layered architecture that separates the user interface, application rules, domain objects, and storage.

For more details, see the [Architecture Overview](docs/ARCHITECTURE.md), including the package structure diagram.

## Current Features

- Add expenses manually.
- Select, create, rename, and delete categories persisted in SQLite. Default categories are initial data and can also be edited or removed.
- Choose a purchase date.
- Add optional notes to an expense.
- Select a receipt image or drag one onto the receipt preview, and read it using Google ML Kit text recognition.
- Extract the receipt total and purchase date.
- Review and confirm receipt information before saving.
- View all recorded expenses.
- View the details of an individual expense and its saved receipt copy, with feedback when a receipt is missing.
- Edit existing expenses.
- Delete expenses.
- Display the total amount spent.
- Compare current and previous calendar-month totals and browse this month’s expenses by category in Spending Insights.
- Set monthly overall and category budgets and see what remains.
- Keep saved expenses, categories, and receipt links across app restarts.
- Show clear messages when input is invalid or an operation succeeds.

## SDK & Tools

- **Android Studio:** Android Studio Rabbit 1 (2026.2.1)
- **Android SDK (minimum):** SDK Platform 37 installed via Android Studio's SDK Manager
- **Compile SDK:** 37.
- **Target SDK:** 37.
- **Java source/target:** Java 17.
- **Run and instrumentation tests:** Android emulator or device running API >26.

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

### Local Persistence

Cashyy uses on-device SQLite by default. On a database version upgrade, Cashyy drops the tables and restores the sample data. For a local demo with seeded, in-memory data, set `USE_FAKE_PERSISTENCE` to `true` in [CashyyApplication.java](app/src/main/java/ca/umanitoba/comp3350/cashyy/application/CashyyApplication.java). Instrumentation tests select their own isolated SQLite store.

## Automated Testing

The automated tests use **JUnit 4.13.2** and live in `app/src/test/java/`. They cover expense validation and editing, storage operations, service behavior and spending totals, receipt text assembly, and receipt total and date parsing. They run on the JVM without a device or emulator.

```sh
./gradlew testDebugUnitTest
```

Android instrumentation tests in `app/src/androidTest/` use **real SQLite**.

Start an unlocked emulator or connect a device running API 26 or newer, then run:

```sh
./gradlew connectedDebugAndroidTest
```

With the emulator or device connected, run the JVM tests, Android tests, lint, and debug build together:

```sh
./gradlew verifyIteration2
```

On Windows, use `.\gradlew.bat verifyIteration2`. The lint report is written to `app/build/reports/lint-results-debug.html`.

## Dependencies

- **AndroidX Activity and AppCompat:** Activity behavior and Android UI support.
- **ConstraintLayout and Material Components:** Layouts and UI components.
- **Google ML Kit Text Recognition:** Bundled, on-device receipt text recognition.
- **Google Play Services Tasks:** For asynchronous recognition results.
- **JUnit:** Local unit tests.
- **Mockito:** Mock persistence for business validation, totals, and failure-path tests.
- **AndroidX SQLite:** On-device SQL storage.
- **AndroidX Test and Espresso:** Instrumentation, navigation, screen assertions, and photo-picker substitution.

Known working dependency versions used in this verification:

| Dependency                                            | Version         |
| ----------------------------------------------------- | --------------- |
| Activity KTX / AppCompat                              | 1.8.0 / 1.6.1   |
| ConstraintLayout / Material                           | 2.1.4 / 1.10.0  |
| Play Services Tasks / bundled ML Kit text recognition | 18.4.1 / 16.0.1 |
| AndroidX SQLite / framework                           | 2.7.1           |
| JUnit / Mockito                                       | 4.13.2 / 5.24.0 |
| AndroidX Test core / runner                           | 1.7.0           |
| AndroidX Test JUnit / Espresso core and intents       | 1.3.0 / 3.7.0   |

Dependency versions are defined in [gradle/libs.versions.toml](gradle/libs.versions.toml).

## Main Screens

- **MainActivity**: The home screen and starting point for the application.
- **AddManualExpenseActivity**: The form for entering an expense manually.
- **ScanReceiptActivity**: The screen for selecting a receipt image and extracting receipt information.
- **ViewExpensesActivity**: The screen for viewing saved expenses and total spending.
- **ViewExpenseDetailsActivity**: The screen for viewing one expense in detail.
- **EditExpenseActivity**: The screen for updating an existing expense.
- **ViewInsightsActivity** compares monthly totals and spending by category.
