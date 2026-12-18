# Visit Log

An Android app for field agents who often have no signal. It logs shop visits, shows today's visits, and syncs them when it can. Every visit is saved on the phone first.

Built with Kotlin, Jetpack Compose, Room and WorkManager.

## Run it

You need the Android SDK (API 35), JDK 17 or 21, and a running emulator or connected phone (Android 8.0 or newer).

```
./gradlew installDebug && adb shell am start -n com.arjun.visitlog/.MainActivity
```

Or open the folder in Android Studio and press Run.

To run the tests, with no emulator needed:

```
./gradlew test
```

## Try it without signal

1. Turn on airplane mode and log two visits. Both show "Waiting to sync".
2. Close the app and open it again. Both are still there.
3. Turn airplane mode off. Both change to "Synced".

To see a failure and a retry, turn on "Demo: make the server fail" and log a visit. It shows "Sync failed, will retry". Turn the switch off, then wait or tap "Sync now".

## How it works

1. Saving writes the visit to Room, then schedules a sync.
2. WorkManager waits for a network, then runs the sync. If a visit fails, it tries again after 10 seconds, 20 seconds, 40 seconds and so on.
3. A visit is marked as synced only after the server accepts it.

Choices worth knowing about:

- **No saved "syncing" state.** If the app dies mid-request, the visit is still unsynced and is sent again, so it can't get stuck.
- **The phone creates each visit's ID.** If the server saves a visit but the reply is lost, the visit is sent again with the same ID, and the server keeps one copy.
- **The unsynced count covers every day.** The list shows only today, so the count makes sure an older unsynced visit isn't hidden.

`SyncEngine.kt` holds the sync logic and has no Android code, so the tests run quickly. `FakeVisitApi.kt` stands in for the server.

## Limits

- The fake server lives in memory and forgets everything when the app closes. Visits on the phone are kept.
- Every failure is retried. A real server could reject a visit for good, and that would need its own status and a way to fix the visit.
- Visits can't be edited or deleted.
- The tests cover the sync logic, not the screens or Room.

## How AI was used

ID8NXT agreed that I could use Claude instead of Codex. Claude wrote the code, the tests and this README from the brief. I built the app in Android Studio and ran it on a Pixel 7 emulator.

## What I'd do next

Handle visits the server rejects for good. Today every failure is retried, so a visit with bad data would be retried forever. I'd give it its own status and let the agent fix it and send it again.
