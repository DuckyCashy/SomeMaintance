# Architecture

SomeMaintance is split into a platform-neutral API, a shared core, and platform adapters.

## Modules
- `some-maintance-api`: immutable maintenance state and the service contract.
- `some-maintance-core`: thread-safe maintenance rules with no server-platform dependency.
- `platforms/*`: platform-specific entrypoints and adapters.

## Responsibilities
The core decides whether a UUID may join based on maintenance state, whitelist membership, and bypass permission. Adapters translate platform events into calls to the core and own platform-specific scheduling, commands, configuration, persistence, and presentation.

## Threading
The core uses thread-safe state and collections. Adapters remain responsible for invoking platform APIs on the correct thread. Folia must use its global, region, and entity schedulers; a conventional Bukkit scheduler adapter is not Folia support.

## Persistence
The Bukkit adapter persists maintenance state and whitelist UUIDs in `config.yml`.

## Proxy semantics
A proxy adapter must explicitly define maintenance scope (entire proxy, server group, or backend). It must fail safely when configured communication is unavailable.
