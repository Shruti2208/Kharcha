# Kharcha

Kharcha is an offline-first Android expense diary. Add an expense, choose a category and date, and see how much you spent in each month. The app currently uses Indian rupees (INR).

## Features

- Add expenses with an amount, title, category, and date. The date defaults to today and can be backdated.
- Browse month-by-month spending, filter by category, and see daily subtotals and a monthly total.
- Save expenses locally with Room. Home updates from a Room-backed `Flow` after a save.
- Choose from four categories: Sasural, Maika, Husband Wife, and Personal.

[View the design mockup](33f66a6f-5f8f-4752-8d2d-243f25c9ad87.png). It includes concepts for History and Analytics.

## Run locally

1. Clone and open the project in Android Studio.

   ```sh
   git clone https://github.com/Shruti2208/Kharcha.git
   ```

2. Install Android SDK 37 with minor API level 1. The Gradle daemon uses JDK 21.
3. Sync Gradle, select the `app` run configuration, and run it on a device or emulator with Android API 24 or higher.

## Architecture

Kharcha uses Kotlin, Jetpack Compose, Material 3, and Navigation Compose. Hilt supplies dependencies, Room handles persistence, and Kotlin coroutines and Flow connect the database to the UI.

```text
Compose screens → ViewModels → ExpenseRepository → Room DAO
Compose screens ← UI state  ← repository Flow  ← Room query
```

- `ui/home` and `ui/addexpense` contain feature screens, ViewModels, and UI state.
- `ui/navigation` contains the app’s routes. `ui/common` and `ui/theme` hold shared presentation code.
- `data/model`, `data/repository`, and `data/local` contain expense models, the repository, and Room persistence.
- `di` contains Hilt bindings. `money` contains shared amount parsing and formatting.

Amounts are stored as whole paise to preserve precision. Room schema snapshots are tracked in [`app/schemas`](app/schemas).

## Planned features

Expense editing and deletion, History, Analytics, and backup and restore.
