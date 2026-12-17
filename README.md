# Kharcha

Kharcha is an offline-first Android expense diary for tracking spending in Indian rupees (INR).

[View the Kharcha project site](https://shruti2208.github.io/Kharcha/).

## Screenshots

Captured on an Android emulator with fictional expenses across six months.

| Home | Add Expense | Analytics |
| :--: | :---------: | :-------: |
| <img src="docs/screenshots/home.webp" width="230" alt="Home showing December expenses grouped by date and the monthly total"> | <img src="docs/screenshots/add-expense.webp" width="230" alt="Add Expense form with amount, title, date, category, and photo controls"> | <img src="docs/screenshots/analytics.webp" width="230" alt="Analytics showing a category spending donut and six months of spending"> |

| History | Filters | Settings |
| :-----: | :-----: | :------: |
| <img src="docs/screenshots/history.webp" width="230" alt="History showing monthly expense totals and counts"> | <img src="docs/screenshots/filters.webp" width="230" alt="Home filters for date range, amount, and photo attachments"> | <img src="docs/screenshots/settings.webp" width="230" alt="Settings showing theme options, category management, and backup and restore"> |

## Features

- **Expenses** — Add, edit, or delete expenses. The date defaults to today and can be backdated. Attach one optional photo and replace or remove it when editing the expense. Deletion asks for confirmation.
- **Categories** — Choose a built-in or active custom category on the expense form. Create custom categories in **Settings → Manage categories**, delete unused ones, or archive ones with expenses to preserve their history.
- **Home** — Browse expenses by month or a custom date range. Combine title search and category chips with amount and photo filters. Expenses are grouped by date, and the total covers the full selected month or range.
- **History** — Browse months with saved expenses, including the current month. Each card shows the total and expense count. Tap a month to open its transactions.
- **Analytics** — See this month’s spending by category in a donut chart and compare monthly totals in a six-month bar chart.
- **Appearance** — Choose System, Light, or Dark in Settings. The app remembers your choice.
- **Backup & restore** — Export a JSON file containing expenses, custom categories, and attached photos. Restore validates the file and asks for confirmation before replacing the data on the device.
- **Privacy** — Enable the optional biometric lock in Settings. Kharcha locks when you open it or return from the background. Unlock with a supported fingerprint or face, or use your device PIN, pattern, or password.

[View the original design mockup](33f66a6f-5f8f-4752-8d2d-243f25c9ad87.png).

## Run locally

1. Clone and open the project in Android Studio.

   ```sh
   git clone https://github.com/Shruti2208/Kharcha.git
   ```

2. Install Android SDK 37 with minor API level 1. The Gradle daemon uses JDK 21.
3. Sync Gradle, select the `app` run configuration, and run it on a device or emulator with Android API 24 or higher.

## Architecture

Kharcha uses Kotlin, Jetpack Compose, Material 3, and Navigation Compose, with ComposeCharts for Analytics and AndroidX Biometric for the app lock. Hilt supplies dependencies, Room stores expense data, and Kotlin coroutines and Flow deliver updates to the UI.

```text
Compose screens → ViewModels → ExpenseRepository → Room DAO
Compose screens ← UI state  ← repository Flow  ← Room query
```

- `ui/home`, `ui/addexpense`, `ui/history`, `ui/analytics`, `ui/settings`, and `ui/privacy` contain feature screens, ViewModels, and UI state.
- `ui/transactions` contains the transaction list, monthly total, and delete dialog used by Home and History. `ui/common` and `ui/theme` hold other shared presentation code, and `ui/navigation` defines app routes.
- `data/model`, `data/repository`, and `data/local` contain data models, the expense repository, and Room persistence. `data/backup` handles JSON export and restore, and `data/photo` processes photo attachments.
- `di` contains Hilt bindings. `money` contains shared amount parsing and formatting.

Amounts are stored as whole paise to preserve precision. Room schema snapshots are tracked in [`app/schemas`](app/schemas).

## Developing new features

Start with [AGENTS.md](AGENTS.md) for Kharcha’s architecture decisions and project conventions. The reusable Android skills link to detailed guides and Kharcha-specific references.

- [Android architecture](docs/skills/android-architecture/SKILL.md) — Structure feature packages and Gradle modules, wire dependencies, and choose data boundaries.
- [Android state management](docs/skills/android-state-management/SKILL.md) — Choose state owners and handle ViewModels, Room flows, and asynchronous actions.
- [Android presentation](docs/skills/android-presentation/SKILL.md) — Build Compose screens with the shared theme, accessible controls, and layouts that adapt.
- [Android testing](docs/skills/android-testing/SKILL.md) — Choose JVM, instrumented, or device checks for a feature or regression.
