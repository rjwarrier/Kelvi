# Kelvi privacy information

[Ranjith Jayadevan (@rjwarrier)](https://github.com/rjwarrier) maintains Kelvi.
Contact: [ranjithj@proton.me](mailto:ranjithj@proton.me).
Kelvi builds on [Voice by Paul Woitaschek and contributors](https://github.com/PaulWoitaschek/Voice).
Paul Woitaschek is the original developer, not the contact for this fork.

## Local data

Kelvi stores your library, progress, bookmarks, saved book details, and listening history on your device.
Audio files stay in your selected folders or on your Audiobookshelf server.

If Android backup is enabled, app data can be included in your device backup.
Audiobookshelf login credentials are excluded from backup.

## Features that use the internet

These features contact external services when you use them:

- Audiobookshelf connects to the server you select and exchanges login details, library data, and playback progress.
- Author lookup uses Wikipedia and Wikidata.
- Cover search uses DuckDuckGo or Google Images and the websites whose images you open or select.
- Goodreads lookup and cover browsing contact the pages you open to find book details or images.
- External links open the selected website in your browser.

These services can receive your search text, page requests, and IP address.
Your selected Audiobookshelf server also receives your credentials and playback data.
Each service applies its own privacy policy.

## Vayana integration

Kelvi can share book details, listening sessions, playback history, and daily counters with Vayana on the same device.
This transfer uses a local Android provider and needs no account or network connection.
Only Vayana with a matching signing key can read it.

The shared data includes book titles and authors. Book and chapter identifiers use SHA-256 hashes.
The export excludes file paths, server addresses, credentials, and audio files.
Vayana stores imported data under its own app storage.
See [Vayana integration](docs/vayana-integration.md) for the complete data fields and access rules.

## Build differences

The FOSS variant contains no Google Firebase, Google Analytics, or Google Play billing libraries.
Its optional network features still contact the services described above.

The Play variant inherits Firebase Crashlytics, consent-based analytics, Remote Config, billing, and review features from Voice.
It needs a separate Firebase configuration for the build.
Its data recipients and access depend on the Firebase project configured by the build distributor.

- Crashlytics can receive error details, device information, app version, and recent logs.
- Analytics stays off until you agree during setup. You can turn it off in settings.
- Remote Config requests settings from the configured Firebase project.
- Billing and review features use Google Play services.

Logs must exclude book names, file names, private addresses, and credentials.
Android exceptions can still contain file details.
See [Firebase privacy information](https://firebase.google.com/support/privacy) for details about Google's services.

## Questions

Contact [ranjithj@proton.me](mailto:ranjithj@proton.me) about this fork or its data handling.
For a build from another distributor, also contact that distributor about its Firebase configuration.
Do not include private library data or credentials in public GitHub issues.

Last updated: 2026-12-14
