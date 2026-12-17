# Platform support

A module is not considered supported merely because it is listed here. Support means the adapter compiles against the platform API, has working lifecycle/event/command integration, and has been tested on a real server.

| Platform | Status | Notes |
|---|---|---|
| Bukkit | Initial implementation | Shared core, login gate, commands, whitelist, MOTD, timed expiration. Needs runtime testing. |
| Spigot | Expected compatible, unverified | Uses Spigot API; test target versions. |
| Paper | Expected compatible, unverified | Bukkit-compatible API; Paper-specific integration not added. |
| Purpur | Expected compatible, unverified | Bukkit-compatible API; unverified. |
| Folia | Not supported | Requires region/global scheduler-aware implementation. |
| Fabric | Planned | Dedicated Fabric loader and event adapter required. |
| Forge | Planned | Dedicated Forge entrypoint and event adapter required. |
| NeoForge | Planned | Dedicated NeoForge entrypoint and event adapter required. |
| Quilt | Planned | Dedicated Quilt loader integration required. |
| Sponge | Planned | Sponge API adapter required. |
| Velocity | Planned | Proxy player connection and backend routing integration required. |
| BungeeCord | Planned | Proxy API adapter required. |
| Waterfall | Planned | Bungee-compatible adapter requires separate testing. |
| Minestom | Planned | Dedicated event/command integration required. |

## Adapter rules
- Keep maintenance decisions in the platform-neutral API/core.
- Adapters own event registration, scheduling, commands, persistence, and messaging.
- Folia must use the appropriate Folia schedulers; never call the Bukkit synchronous scheduler from region/entity callbacks.
- Proxy adapters must define whether maintenance applies to the whole proxy, a server group, or one backend.
- Each adapter needs integration tests or a documented manual test matrix before support status is upgraded.
