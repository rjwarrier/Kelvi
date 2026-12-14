# Kelvi changelog

## Unreleased

These changes are present in the Kelvi branch. This list does not indicate a published release.

### Library and book details

- Show listening statistics on the home screen.
- Add book actions, file health checks, and library removal.
- Save custom book details and use them throughout the app.
- Add Goodreads metadata lookup and cover browsing.
- Refine the library and book details layouts.

### Playback and settings

- Put chapter access in the player toolbar.
- Simplify speed and sleep timer controls.
- Keep the toolbar within its layout bounds.
- Improve settings search and accessibility.
- Apply Vayana colors, JetBrains Mono, and Kelvi branding.
- Add Kelvi source links, release links, and original Voice credit to About.

### Vayana integration

- Share books, listening sessions, playback history, and daily counters on the same device.
- Restrict access to Vayana with a matching signing key.
- Support incremental usage transfer to avoid duplicate listening time.

See [Vayana integration](docs/vayana-integration.md) for data fields and signing requirements.

### Build checks

- Retry Maven requests after rate limits during CI builds.
- Archive test reports for failed builds.

## Original project

Kelvi builds on [Voice](https://github.com/PaulWoitaschek/Voice) by Paul Woitaschek and contributors.
See [Voice releases](https://github.com/PaulWoitaschek/Voice/releases) for the original project's release history.
