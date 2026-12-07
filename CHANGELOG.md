# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project follows [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [1.0.0] - 2026-12-08

### Added

- **Live Ping/FPS HUD** — displays live FPS and ping in a configurable corner while playing or chatting, hiding in the
  top corners when the F3 debug screen is open. Enabled by default, with options for either metric alone, compact or
  labeled text, and a 50–200% scale.

### Changed

- The Mixins page now groups mixins by feature and only lists those available for the current Minecraft version and
  installed dependencies.
- Config file moved to `config/gizmoclienttweaks/gizmoclienttweaks.json`. Existing `config/gizmoclienttweaks.json` from
  0.1.0 is migrated automatically on first launch.
- Writes `config/gizmoclienttweaks/available_mixins.txt` listing mixin class names that can be added to
  `disabled_mixins` in the config.
- On Fabric, the title screen integration now requires both Mod Menu and the optional `fabric-screen-api-v1` module.

### Removed

- Removed the unused `fabric-rendering-v1` dependency on Fabric.

### Fixed

- On NeoForge, the multiplayer server list no longer marks servers as incompatible because they don't have this mod
  installed.
- **Client Ping Refresh** now matches your own player list entry by server-assigned UUID instead of launcher username,
  and binds active ping samples to the current server connection so switching servers never carries over stale latency.
- **Remove Realms button** now hides the Realms button even when multiplayer is disabled, keeps title screen button
  layout consistent on 1.21.1, and supports all Mod Menu button styles.
- An unreadable or invalid config now falls back to defaults at startup and keeps the last valid settings when
  reloaded. A failed 0.1.0 migration still uses the old file when it can be read.
- If saving the config fails, the old file is kept and a notification explains the failure.
- **Numeric ping** now skips incomplete rules instead of breaking the display, and the config screen rejects an invalid
  range before saving.
- **Client Ping Refresh** now updates correctly on NeoForge 1.21.1.
- **Unfocused FPS limit** now also applies on the title screen.
- The Fabric build for Minecraft 1.21 and 1.21.1 now declares only those versions as compatible.

## [0.1.0] - 2026-11-06

First release of the client-side mod, for Minecraft 1.21.1, 1.21.11, 26.1.x, 26.2 and 26.3 on Fabric and NeoForge,
plus 26.4 snapshots on Fabric.

### Added

- **Numeric ping** — shows the latency next to the connection bars in the player list, with an option to hide the bars.
  The color comes from the first matching rule; rules are expressions such as `> 600`, `>= 0` or `*`, each with its own
  color and opacity.
- **Client ping refresh** — sends its own ping requests at a 1–29 second interval and uses the measured round-trip time
  for your own entry, so it stays current instead of waiting for the server to update it.
- **Unfocused FPS limit** — caps the frame rate while the window is unfocused (10 FPS by default, 0 disables) and
  restores your normal limit when focus returns.
- **Unfocused mute** — mutes all game audio while the window is unfocused.
- **Hide fire overlay** — hides the first-person fire overlay while you have Fire Resistance or are in Creative mode.
- **Remove Realms button** — removes the Realms button from the title screen and moves the remaining buttons up to fill
  the gap.
- **Hide insecure warning toast** — hides the toast shown when joining a server that is not secure.
- **Language code filter** — lets the language selection search match language codes such as `en_US` or `enUS`
  (Minecraft 1.21.11 and newer).
- **Config screen** — built on Cloth Config and reachable from Mod Menu on Fabric and from the mod list on NeoForge.
  Without Cloth Config it opens a notice with buttons to reload the config or open its folder instead.
- **Per-mixin switches** — the config screen lists every applied mixin and can disable individual ones; changes take
  effect after a restart.

Settings are stored in `config/gizmoclienttweaks/gizmoclienttweaks.json`. Cloth Config and Mod Menu are optional; the
mod works without them.

[Unreleased]: https://github.com/my-mc-mods/client-tweaks-mod/compare/v1.0.0...main
[1.0.0]: https://github.com/my-mc-mods/client-tweaks-mod/compare/a88980c...v1.0.0
[0.1.0]: https://www.curseforge.com/minecraft/mc-mods/clienttweaks/files/9467854
