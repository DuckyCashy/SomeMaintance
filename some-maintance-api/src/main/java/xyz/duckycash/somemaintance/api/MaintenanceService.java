package xyz.duckycash.somemaintance.api;

import java.time.Instant;
import java.util.UUID;

/** Public API implemented by the shared maintenance core. */
public interface MaintenanceService {
    MaintenanceState state();
    void enable(String reason, Instant scheduledEnd);
    void disable();
    boolean isWhitelisted(UUID playerId);
    void addToWhitelist(UUID playerId);
    void removeFromWhitelist(UUID playerId);
    boolean canJoin(UUID playerId, boolean hasBypassPermission);
}
