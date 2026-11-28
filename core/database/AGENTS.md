# core/database/

The app's one Room database (ADR-0007, ADR-0053). A Feature reads it through its `data` Layer to work offline.

## Where things go

- Entities and DAOs live here, next to `AppDatabase`, because `@Database` has to list them. A Feature's `data` maps
  them to its domain types. Only `data`, `core/*` and the Composition root import Room (`[AF-ARCH-13]`).
- All code is common, except one seam.

## The single `actual`

`PlatformDatabaseBindings` is the only hand-written `actual` (`[AF-DB-01]`). It only decides where the file lives:

- Android: the app's private databases folder (`Context.getDatabasePath`).
- Desktop: the per-user data folder of `AppDirs` in `core/common`: `$XDG_DATA_HOME/<app>/`, by default
  `~/.local/share/<app>/` (ADR-0050).
- The offline sample uses an in-memory database, so it never replaces the live app's cache.

The driver and the query dispatcher are set once, in common code. Room generates `AppDatabaseConstructor`'s `actual`.

## Migrations

- Changing an entity changes the schema: raise `version` in `AppDatabase` and add an `AutoMigration`, or a
  hand-written `Migration` where Room can't infer it (a rename, a split). Otherwise users lose what is stored.
- Room exports each version's schema to `schemas/`, which is committed: commit the new file and never edit an old one.
- Test each migration from every older version with Room's `MigrationTestHelper`, in `src/jvmTest/`.

## Tests

They run on the JVM with the bundled SQLite driver and an in-memory database, never mocks (`[AF-TEST-01]`).
