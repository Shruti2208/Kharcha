# Kharcha data and backups

## Room and storage

- Start with [ExpenseDatabase](../../../../app/src/main/java/com/example/kharcha/data/local/ExpenseDatabase.kt), [DatabaseProvider](../../../../app/src/main/java/com/example/kharcha/data/local/DatabaseProvider.kt), and [the exported Room schemas](../../../../app/schemas). Change the schema version and add a preserving migration when persisted tables change. The destructive fallback is limited to the original version 1 development database.
- Keep built-in category keys stable. Custom categories have their own Room table and stable keys. Preserve case-insensitive name uniqueness, including archived names. Delete a custom category only when it has no expenses. Archive used categories so their existing expenses and reports keep their category.
- Keep photo decoding and compression in [data/photo](../../../../app/src/main/java/com/example/kharcha/data/photo). Store photo bytes separately from expenses so list queries stay lightweight. Keep saving a photo and its expense transactional, and preserve cascading photo deletion.

## Backup and restore

- Inspect [BackupRepository](../../../../app/src/main/java/com/example/kharcha/data/backup/BackupRepository.kt) and [BackupJson](../../../../app/src/main/java/com/example/kharcha/data/backup/BackupJson.kt) when changing persisted fields. The JSON format has its own version. Version 1 has no photos, version 2 adds photos, and version 3 also preserves whether a category is archived.
- Export expenses, custom categories, and photos from a consistent Room snapshot. Validate the full file before confirmation. Check format and version, IDs, category and attachment references, and image bounds.
- Keep restore transactional and ask for confirmation before replacing the device data. A failure during restore must roll back the replacement, including photo deletions and inserts.
- Use [BackupTest](../../../../app/src/androidTest/java/com/example/kharcha/data/backup/BackupTest.kt) for existing round-trip, compatibility, and rollback coverage. For schema changes, also verify an upgrade using data created with the supported earlier schema.
