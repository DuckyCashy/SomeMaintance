# SomeMaintance

A customizable Minecraft maintenance system with a shared core and platform adapters.

> [!WARNING]
> SomeMaintance is still in development. The first adapter is an initial Bukkit implementation and needs testing on real servers. Do not use it as your only access-control mechanism on a production network.

## Implemented in the initial Bukkit adapter

- Enable and disable maintenance without stopping the server.
- Deny new connections while maintenance is active.
- Permission bypass with `somemaintance.bypass`.
- UUID whitelist, including offline players.
- Optionally kick existing non-whitelisted players when maintenance starts.
- Configurable reason and kick messages.
- Timed maintenance and automatic expiration (`/sm on 30m reason`).
- Configurable maintenance server-list MOTD.
- Persist state and whitelist in `config.yml`.
- Reload configuration and saved state.

## Planned / not yet implemented

Dedicated Folia scheduler support; Fabric, Forge, NeoForge, Quilt, Sponge, Velocity, BungeeCord, Waterfall, and Minestom adapters; scheduled start times; proxy synchronization; rich text components; server icon changes; web/API controls; cross-server storage.

## Platform status

| Platform | Status |
|---|---|
| Bukkit | Initial implementation; needs runtime testing |
| Spigot / Paper / Purpur | Expected Bukkit API compatibility; unverified |
| Folia | Not supported; dedicated scheduler required |
| Fabric / Forge / NeoForge / Quilt | Planned |
| Sponge | Planned |
| Velocity / BungeeCord / Waterfall | Planned |
| Minestom | Planned |

A platform is only marked supported after its adapter is implemented, built, and tested. See [platform support](docs/PLATFORM_SUPPORT.md).

## Requirements

- Java 21 or newer.
- Gradle 8.10.2 or newer.
- Bukkit-compatible server API (currently Spigot API 1.21.4).

## Build

On Windows, run `build.bat`. With Gradle installed, run:

```bash
gradle clean build
```

The plugin JAR is written to `platforms/bukkit/build/libs/`. GitHub Actions also builds and tests the project on pushes and pull requests.

## Commands

The adapter registers `/somemaintance` and `/sm`.

| Command | Description |
|---|---|
| `/sm` | Show help |
| `/sm on [reason]` | Enable maintenance |
| `/sm on <duration> [reason]` | Enable for `30s`, `15m`, `2h`, or `1d` |
| `/sm off` | Disable maintenance |
| `/sm status` | Show state, reason, end time, and whitelist count |
| `/sm whitelist add <player>` | Add an online or offline player |
| `/sm whitelist remove <player>` | Remove a player |
| `/sm whitelist list` | List whitelist entries |
| `/sm reload` | Reload configuration and persisted state |

Permissions: `somemaintance.admin`, `somemaintance.bypass`, and `somemaintance.notify` (all default to operators).

## Project layout

- `some-maintance-api` — platform-neutral API and immutable state.
- `some-maintance-core` — thread-safe maintenance rules and unit tests.
- `platforms/bukkit` — Bukkit-compatible server adapter.
- `docs` — architecture and platform support notes.

Version format: `27.1` (year.release). License: GPL-3.0.
