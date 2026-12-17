package xyz.duckycash.somemaintance.api;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

/** Immutable snapshot of the server's maintenance state. */
public record MaintenanceState(boolean enabled, String reason, Instant enabledAt, Instant scheduledEnd) {
    public MaintenanceState {
        reason = Objects.requireNonNullElse(reason, "");
    }

    public static MaintenanceState disabled() {
        return new MaintenanceState(false, "", null, null);
    }

    public Optional<Instant> endTime() {
        return Optional.ofNullable(scheduledEnd);
    }
}
