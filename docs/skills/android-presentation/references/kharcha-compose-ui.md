# Kharcha Compose UI

## Use the existing screen structure

- Open the feature package and its route in [KharchaApp](../../../../app/src/main/java/com/example/kharcha/ui/navigation/KharchaApp.kt). Keep screen state collection at the route or screen boundary and put callbacks and display state into reusable composables. Preserve screen state that users expect to keep when navigating back, such as the selected month, category, or search text.
- Reuse the [shared transaction UI](../../../../app/src/main/java/com/example/kharcha/ui/transactions) for rows, daily grouping, monthly totals, and delete confirmation. Use the existing [expense page header](../../../../app/src/main/java/com/example/kharcha/ui/common/ExpensePageHeader.kt) for secondary screens.
- Use [KharchaTheme](../../../../app/src/main/java/com/example/kharcha/ui/theme/Theme.kt) and Material 3 color roles so the screen works in light and dark mode. Follow the blush and mauve palette, rounded surfaces, and generous spacing. Keep floral details in headers or empty states and keep expense rows easy to scan.

## Preserve feature behavior

- On Home, intersect case-insensitive title search with the selected month and category. The monthly total is for the whole selected month. Keep the inline delete action separate from tapping the row to edit.
- In Add Expense, keep the save action connected to its ViewModel and return to the previous screen after Room confirms the save. Preserve the existing category picker, date validation, and photo controls when editing form layout.
- History includes the current month and earlier months with expenses. Its cards open the matching month’s transactions. Analytics uses this month for the category donut and includes the current month plus the previous five in the bar chart, including zero-spend months. Use ComposeCharts for the existing charts and the shared currency formatter for exact labels.
- Check the affected screen with populated and empty data. Where relevant, check keyboard layout, large text, back navigation, and both theme modes.
