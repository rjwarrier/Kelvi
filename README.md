# Kelvi

[![CI](https://github.com/rjwarrier/Kelvi/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/rjwarrier/Kelvi/actions/workflows/ci.yml)
[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](LICENSE.md)

An Android audiobook player by [Ranjith Jayadevan (@rjwarrier)](https://github.com/rjwarrier).

**From the Labs of RJ | Vibe Coded | Made in India 🇮🇳**

Kelvi plays your audiobook files, remembers your place, and shares listening statistics with Vayana on your device.
It builds on [Voice](https://github.com/PaulWoitaschek/Voice), created by Paul Woitaschek and the Voice contributors.

## Features

- Play local audiobooks, or connect to your own Audiobookshelf server.
- Resume playback, navigate chapters, and save bookmarks.
- Set a sleep timer, change playback speed, skip silence, and adjust volume gain.
- Listen through Android Auto or control playback with the home screen widget.
- View listening statistics and share recorded usage with Vayana through a local connection.

## Recent Kelvi changes

- Updated library, player, book details, and settings layouts.
- Added Vayana colors, JetBrains Mono, and the Kelvi headband icon.
- Added saved book details, Goodreads metadata lookup, and cover browsing.
- Added book actions, file health checks, and removal from the library.
- Moved chapter access to the player toolbar and simplified listening controls.
- Improved settings search, accessibility, and toolbar layout.
- Added Vayana usage transfer, with incremental updates to avoid duplicate listening time.

See the [changelog](CHANGELOG.md) and [Vayana integration guide](docs/vayana-integration.md) for details.

## Get Kelvi

Check [Kelvi releases](https://github.com/rjwarrier/Kelvi/releases) for available builds, or build the app yourself.
Kelvi uses the Android package `com.mj.kelvi` and requires Android 9 or newer.
Voice downloads from Google Play and F-Droid are the original app, with a separate package.

```sh
git clone https://github.com/rjwarrier/Kelvi.git
cd Kelvi
./gradlew :app:assembleFossDebug
```

On Windows, use `.\gradlew.bat :app:assembleFossDebug`.
The APK is written to `app/build/outputs/apk/foss/debug/`.
See [Development](docs/development.md) for setup and checks.

## Developer and feedback

- Developer: [Ranjith Jayadevan (@rjwarrier)](https://github.com/rjwarrier).
- Email: [ranjithj@proton.me](mailto:ranjithj@proton.me).
- Bugs, feature requests, and questions: [Kelvi issues](https://github.com/rjwarrier/Kelvi/issues).

Read the [contribution guide](CONTRIBUTING.md), [architecture guide](docs/architecture.md), and [privacy information](PRIVACY.md).

## Credits and license

Kelvi is a fork of [Voice by Paul Woitaschek and contributors](https://github.com/PaulWoitaschek/Voice).
Their work provides the player, library, playback services, integrations, and modular Android foundation.
Ranjith Jayadevan maintains the Kelvi changes described above.

Kelvi retains the [GNU GPLv3 license](LICENSE.md) and the original copyright notices.
You can support the original project through [Paul Woitaschek's GitHub Sponsors page](https://github.com/sponsors/PaulWoitaschek).
