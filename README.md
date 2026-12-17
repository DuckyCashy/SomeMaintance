<p align="center">
  <img src="YOUR_IMAGE_URL_HERE" alt="SomeMaintance logo" width="15%">
</p>

<h1 align="center">SomeMaintance</h1>

<p align="center">
  A customizable Minecraft maintenance-mode project with the goal of supporting multiple server platforms, loaders, and proxies.
</p>

<p align="center">
  <a href="https://github.com/DuckyCashy/SomeMaintance"><img alt="GitHub Repository" src="https://img.shields.io/badge/GitHub-Repository-181717?logo=github&logoColor=white"></a>
  <img alt="Version" src="https://img.shields.io/badge/Version-27.1-blue">
  <img alt="Status" src="https://img.shields.io/badge/Status-In%20Development-orange">
  <img alt="License" src="https://img.shields.io/badge/License-GPL--3.0-blue">
</p>

> [!WARNING]
> **SomeMaintance is still in development.** The project is not ready for production use. Features, configuration options, and platform integrations may change before the first stable release.

## What it does

SomeMaintance is being developed to make it easier to temporarily restrict access to a Minecraft server while maintenance or updates are taking place.

The goal is to provide one consistent maintenance system across as many Minecraft platforms as possible, instead of maintaining completely separate projects for every platform.

### Planned features

- **Maintenance Mode** - Enable or disable maintenance without shutting down the server.
- **Custom Kick Messages** - Show players a configurable message when maintenance is enabled.
- **Maintenance Whitelist** - Allow selected players to join while the server is under maintenance.
- **Permission Bypass** - Let authorized players bypass maintenance restrictions.
- **Maintenance Reasons** - Set a reason that can be displayed to players.
- **Scheduled Maintenance** - Automatically enable maintenance at a configured time.
- **Automatic Expiration** - Automatically disable maintenance after a configured duration.
- **Custom Server List MOTD** - Display a maintenance message in the multiplayer server list.
- **Multi-Platform Support** - Share common maintenance logic across different server platforms and loaders.
- **Customizable Configuration** - Keep messages and behavior configurable.

> [!NOTE]
> This is the intended feature set, not a claim that every feature is already implemented. The README will be updated as features are completed and tested.

## Platform Support

The long-term goal is to support a wide range of Minecraft server platforms.

| Platform | Status |
|----------|--------|
| Bukkit | Initial adapter |
| Spigot | Planned |
| Paper | Planned |
| Folia | Planned |
| Purpur | Planned |
| Fabric | Planned |
| Forge | Planned |
| NeoForge | Planned |
| Quilt | Planned |
| Sponge | Planned |
| Velocity | Planned |
| BungeeCord | Planned |
| Waterfall | Planned |
| Minestom | Planned |

Platform support is tracked separately because each platform has its own APIs and implementation requirements. Proxy platforms and region-threaded platforms such as Folia also need dedicated handling.

**A platform should only be marked as supported once its integration has been implemented and tested.**

## Getting Started

There is no stable release available yet.

Once the first release is ready, this section will include download links and installation instructions for each supported platform.

For now, you can build and experiment with the source code.

## Commands

The initial Bukkit adapter provides the following commands:

| Command | Description |
|---------|-------------|
| `/somemaintance on [reason]` | Enable maintenance mode, optionally with a reason. |
| `/somemaintance off` | Disable maintenance mode. |
| `/somemaintance status` | Display the current maintenance status. |
| `/somemaintance whitelist add <player>` | Add an online player to the maintenance whitelist. |
| `/somemaintance whitelist remove <player>` | Remove a player from the maintenance whitelist. |

Commands and behavior may change as the shared API and platform adapters develop.

## Building from Source

### Prerequisites

- **Java** - A JDK compatible with the project's Gradle configuration.
- **Gradle** - Required to run the build. The repository's Windows build script uses the Gradle installation available on your PATH.

### Build

1. **Clone the repository**
   ```bash
   git clone https://github.com/DuckyCashy/SomeMaintance.git
   cd SomeMaintance
   ```

2. **Build the project**
   
   On Windows:
   ```bat
   build.bat
   ```

   Or run Gradle directly:
   ```bash
   gradle build
   ```

Build output is generated in each module's `build/libs/` directory.

> [!NOTE]
> The project is under active development. Build requirements and module names may change as more platform integrations are added.

## Project Structure

SomeMaintance is designed around a shared core with separate platform adapters.

| Module | Purpose |
|--------|---------|
| `some-maintance-api` | Platform-independent API and maintenance state definitions. |
| `some-maintance-core` | Shared maintenance logic used by platform integrations. |
| `platforms/` | Platform-specific implementations and entry points. |

This structure keeps common behavior in one place while allowing each platform to handle its own events, commands, scheduling, and connection lifecycle.

## Versioning

SomeMaintance uses the following version format:

`27.1`

- **27** - Project version year.
- **1** - Release number for that year.

Additional versioning details may be introduced if needed as the project grows.

## Contributing

Contributions, bug reports, and suggestions are welcome.

Before submitting a platform integration, please make sure it uses the platform's actual API and has been tested on that platform. A platform being listed in the support table does not mean its integration is complete.

## Links

- **GitHub:** https://github.com/DuckyCashy/SomeMaintance
- **Issues:** https://github.com/DuckyCashy/SomeMaintance/issues
- **Releases:** https://github.com/DuckyCashy/SomeMaintance/releases

---

<p align="center">
  Made for Minecraft server owners.
</p>
