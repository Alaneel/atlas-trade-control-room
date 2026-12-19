package com.gic.health;
import org.junit.jupiter.api.Test;
import org.springframework.boot.actuate.health.Status;
import static org.junit.jupiter.api.Assertions.*;
class HealthBehaviorTest {
    @Test void reportsCurrentServiceStatus() {
        var health = new CustomHealthIndicator().health();
        assertEquals(Status.UP, health.getStatus());
        assertTrue(health.getDetails().containsKey("status"));
    }
}
