package xyz.duckycash.somemaintance.core;

import xyz.duckycash.somemaintance.api.MaintenanceService;
import xyz.duckycash.somemaintance.api.MaintenanceState;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Thread-safe, platform-independent maintenance rules. */
public final class DefaultMaintenanceService implements MaintenanceService {
    private volatile MaintenanceState state = MaintenanceState.disabled();
    private final Set<UUID> whitelist = ConcurrentHashMap.newKeySet();

    @Override public MaintenanceState state() { return state; }

    @Override
    public void enable(String reason, Instant scheduledEnd) {
        state = new MaintenanceState(true, reason, Instant.now(), scheduledEnd);
    }

    @Override public void disable() { state = MaintenanceState.disabled(); }
    @Override public boolean isWhitelisted(UUID playerId) { return whitelist.contains(playerId); }
    @Override public void addToWhitelist(UUID playerId) { whitelist.add(playerId); }
    @Override public void removeFromWhitelist(UUID playerId) { whitelist.remove(playerId); }

    @Override
    public boolean canJoin(UUID playerId, boolean hasBypassPermission) {
        if (!state().enabled()) return true;
        return hasBypassPermission || isWhitelisted(playerId);
    }
}
