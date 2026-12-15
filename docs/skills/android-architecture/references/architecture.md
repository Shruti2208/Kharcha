# Android feature architecture

## Choose the boundary

Start from the feature's entry point and identify the UI, state owner, and data it needs. In Kharcha, a new feature usually starts as `app/src/main/java/com/example/kharcha/ui/<feature>`. Add only the classes the feature uses. For a screen that displays existing state, a screen and an existing ViewModel may suffice.

Use a separate Gradle module when another app or feature needs to reuse it, when a concrete dependency boundary is needed, or when measured build cost justifies it. For a new module, register it in [settings.gradle.kts](../../../../settings.gradle.kts), choose Android or Kotlin/JVM based on its platform dependencies, and keep dependency versions in the [version catalog](../../../../gradle/libs.versions.toml). Put code shared by several features behind a narrow API and keep the dependency direction acyclic.

| Component | Responsibility |
| --- | --- |
| Screen | Renders UI state, forwards user actions, and bridges Android or Compose UI contracts. |
| ViewModel | Coordinates actions and turns repository data into state for the screen. |
| Repository | Exposes application data and owns persistence or source-of-truth decisions. |
| Data source | Contains Room queries, preference storage, or platform I/O. |
| Domain logic | Holds reused or complex rules that warrant a home independent of a screen. |

## Wire a feature end to end

1. Reuse the app's repository and model contracts where they express the needed operation. Add a repository operation when the feature introduces a new data responsibility.
2. Wire dependencies using the existing Hilt conventions. Introduce a binding or provider when injection requires it.
3. Connect the normal entry point in [KharchaApp](../../../../app/src/main/java/com/example/kharcha/ui/navigation/KharchaApp.kt). Use the destination lifecycle for feature ViewModels and an app-level owner for state shared across destinations.
4. Decide whether navigation should pass an ID or a small argument. Let the destination load its own data from the source of truth.

Kharcha keeps shared transaction presentation in `ui/transactions` and general Compose components in `ui/common`. Keep new components in the owning feature until sharing solves a concrete use case. Keep Android storage details in the data layer and existing entry points compatible when moving code.
