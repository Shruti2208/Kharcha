# Working on Kharcha

Kharcha is an offline-first Android expense diary. The [README](README.md) describes the shipped features and local setup. The [original mockup](33f66a6f-5f8f-4752-8d2d-243f25c9ad87.png) is the visual reference.

## Project skills

When starting a feature or module, begin with Android architecture. Open the relevant `SKILL.md` files as the work moves into state, presentation, or testing. Each entry point links to its detailed guide and any Kharcha-specific rules.

| When working on | Skill | Guide |
| --- | --- | --- |
| Feature packages, Gradle modules, Hilt, or data access | [Android architecture](docs/skills/android-architecture/SKILL.md) | [Feature architecture](docs/skills/android-architecture/references/architecture.md) |
| State ownership, ViewModels, Room Flow, or asynchronous actions | [Android state management](docs/skills/android-state-management/SKILL.md) | [State and effects](docs/skills/android-state-management/references/state-management.md) |
| Compose screens, layout, theme, navigation, or accessibility | [Android presentation](docs/skills/android-presentation/SKILL.md) | [Compose presentation](docs/skills/android-presentation/references/presentation.md) |
| Test coverage, regressions, or device verification | [Android testing](docs/skills/android-testing/SKILL.md) | [Test levels and checks](docs/skills/android-testing/references/testing.md) |

## Architecture decisions

- **UI and state.** Feature packages such as `ui/home` own their screens and ViewModels. Compose renders state collected with lifecycle awareness. ViewModels coordinate business logic and expose results. [KharchaApp](app/src/main/java/com/example/kharcha/ui/navigation/KharchaApp.kt) owns the Navigation Compose routes, and Hilt supplies ViewModels and data dependencies.
- **Shared presentation.** Home and History reuse `ui/transactions` for dated expense lists, totals, and deletion confirmation. Reusable visual components go in `ui/common`. Keep a screen responsible for wiring, and extract cohesive sections such as the expense form into small composables.
- **Persistence.** Room is the source of truth for expenses, custom categories, and photos. `ExpenseRepository` is the interface and `ExpenseRepositoryImpl` adapts Room. Keep DAOs and entities in `data/local`, backup code in `data/backup`, and image processing in `data/photo`. Preference storage handles theme and the device-specific lock setting.
- **Amounts and dates.** Persist expense amounts as integer paise, aggregate exactly, and use [ExpenseCurrency](app/src/main/java/com/example/kharcha/money/ExpenseCurrency.kt) for input and display. Persist expense dates as calendar epoch days. Interpret those days in UTC when grouping expenses to retain the date chosen by the user.
- **Dependencies.** Keep versions in [the Gradle version catalog](gradle/libs.versions.toml). Check the app build file and Gradle JVM criteria when setup requirements change.

## Working agreement

- Match the user's requested scope. For a guidance request, provide the next step without editing the project. For an implementation request, make the requested edits and preserve existing behavior around them.
- Run commands, builds, and Git operations within the user's authorization. Report which checks ran and which Android behavior still needs device verification.
