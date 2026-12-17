package xyz.duckycash.somemaintance.core;

import org.junit.jupiter.api.Test;
import java.time.Instant;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class DefaultMaintenanceServiceTest {
    @Test void startsDisabledAndAllowsEveryone() {
        var service = new DefaultMaintenanceService();
        assertFalse(service.state().enabled());
        assertTrue(service.canJoin(UUID.randomUUID(), false));
    }

    @Test void deniesNonWhitelistedPlayersDuringMaintenance() {
        var service = new DefaultMaintenanceService();
        service.enable("Updating", null);
        assertFalse(service.canJoin(UUID.randomUUID(), false));
    }

    @Test void allowsBypassAndWhitelist() {
        var service = new DefaultMaintenanceService();
        var allowed = UUID.randomUUID();
        service.enable("Updating", null);
        service.addToWhitelist(allowed);
        assertTrue(service.canJoin(allowed, false));
        assertTrue(service.canJoin(UUID.randomUUID(), true));
    }

    @Test void storesScheduledEnd() {
        var service = new DefaultMaintenanceService();
        var end = Instant.now().plusSeconds(60);
        service.enable("Restart", end);
        assertEquals(end, service.state().scheduledEnd());
    }
}
