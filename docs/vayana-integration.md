# Vayana integration

Kelvi shares its recorded usage with Vayana on the same Android device.
No account or network connection is needed for the transfer.

The endpoint is `content://com.mj.kelvi.usage/snapshot`.
It returns a JSON stream with schema version 1.
Only `com.vayana.app` can open it.

Add `?since=<epoch millis>` to get only the sessions and events that end at or after that time.
Counters then start one day earlier, because they store a local date only.
Books are always complete.
The `since` field in the result is null for a full snapshot.
The `com.mj.kelvi.permission.READ_USAGE_STATS` permission also requires the same signing key.

## Shared data

- Books: title, author, series, position, duration, speed, silence skipping, gain, and completion dates.
- Sessions: actual listening time, audio time, start, end, time zone offset, and completion.
- Playback history: recorded actions, their source, chapter, and positions.
- Daily counters: every stored usage counter, including playback controls and audio outputs.

Book and chapter identifiers are SHA-256 hashes.
The export contains no file paths, server addresses, credentials, or audio files.
History contains only the events Kelvi still retains.
This bridge shares recorded playback usage; it does not measure screen time or network traffic.

Vayana imports sessions into its reading statistics as audiobook listening.
It uses actual listening time, so speed changes do not inflate totals.
Stable source and session identifiers prevent duplicate imports.
Deleted books, deleted sessions, and reading resets in Vayana are respected.
Vayana also retains each source's full snapshot under its private `files/kelvi-usage/` directory.
Detailed counters and history are retained there; they have no dedicated Vayana charts yet.

Vayana checks at launch, on foreground entry, and after Kelvi signals database changes.
Kelvi sends that signal 30 seconds after the last change, so playback does not cause a sync each time it saves.
Vayana reads a full snapshot once a day and incremental snapshots at other times.
A background job checks every 15 minutes, subject to Android scheduling.
An app that was force-stopped must be opened before Android runs its jobs again.

## Signing and checking

Debug builds normally share Android's local debug key.
Release builds must use Vayana's signing key too.
Kelvi accepts Vayana's existing signing properties format:

```powershell
.\gradlew.bat :app:assembleFossRelease '-Pkelvi.vayanaSigningProperties=C:/Projects/Vayana/keystore.properties'
```

`VAYANA_KEYSTORE_PROPERTIES` can also supply that properties file.
Relative keystore paths resolve against the properties file's directory.
Keep signing files and passwords outside version control.

Install builds of both apps, then listen in Kelvi and open Vayana.
The audiobook and its listening time should appear in Vayana.
Open Vayana again and confirm the time has not doubled.
Listen longer and confirm only the extra time is added.
The complete transfer should also succeed without a network connection.
