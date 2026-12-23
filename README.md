# ShopVisits

Field agent app: log a shop visit, see today's visits, and never lose a visit when offline.

## Run it
1. Open in Android Studio (Ladybug or newer), let Gradle sync.
2. Run the `app` configuration on an emulator (API 24+).
   Or from CLI: `./gradlew installDebug`
3. Run unit tests: `./gradlew test`

## What it does
- **Today's visits** screen lists visits logged today, newest first, each with a
  `✓ Synced` / `⟳ Pending` badge.
- **Log a visit** form captures shop name, outcome (Sold / Follow-up / No interest) and note.
- Visits are persisted in **Room** (SQLite), so they survive app restarts and process death.
- **Sync** uploads pending visits to a fake endpoint (`FakeSyncApi`, ~50% failure rate)
  one at a time. On failure it retries with exponential backoff (1s, 2s, 4s), up to 4 attempts,
  and re-triggers whenever the visit list changes.

## Layout
- `data/` — Room entity, DAO, database, repository
- `sync/` — `FakeSyncApi` (stub endpoint) and `SyncManager` (retry/backoff)
- `ui/` — `MainActivity`, `LogVisitActivity`, `VisitAdapter` (XML layouts, view binding)
- `test/` — `SyncManagerTest` covers success and failure paths of `syncOnce()`

## What I'd do next
1. **Extract `SyncApi` and repository interfaces** so `SyncManager` is testable without Room
   (currently the test uses small inline fakes; an interface makes it cleaner and lets me
   inject a deterministic clock/random).
2. **WorkManager** instead of `lifecycleScope` for sync, so retries survive app death and
   respect battery/network constraints (and use `NetworkType.CONNECTED`).
3. **Photo per visit** (stretch): `ActivityResultContracts.TakePicture`, store URI in the
   `Visit` row, upload as multipart in `FakeSyncApi`.
4. Real endpoint + auth, and a "last synced" timestamp per visit.
