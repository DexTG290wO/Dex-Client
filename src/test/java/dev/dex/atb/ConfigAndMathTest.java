package dev.dex.atb;

import dev.dex.atb.config.ModConfig;
import dev.dex.atb.util.MathUtils;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConfigAndMathTest {

    @Test
    void mathUtilsClampAndPercent() {
        assertEquals(5, MathUtils.clamp(10, 0, 5));
        assertEquals(0, MathUtils.clamp(-1, 0, 5));
        assertEquals(50.0, MathUtils.percent(1, 2));
        assertEquals(0.0, MathUtils.percent(0, 0));
        assertTrue(MathUtils.smoothstep(0.5) > 0.4 && MathUtils.smoothstep(0.5) < 0.6);
    }

    @Test
    void configSanitizeEnforcesHardLimits() {
        ModConfig c = new ModConfig();
        c.material.maxBudget = 999_999;        // above 500k cap
        c.material.maxListingThreshold = 9_000_000; // above 1M cap
        c.server.enabled = true;              // but rules NOT confirmed
        c.server.rulesConfirmed = false;

        boolean changed = c.sanitize();

        assertTrue(changed);
        assertEquals(500_000, c.material.maxBudget);
        assertEquals(1_000_000, c.material.maxListingThreshold);
        assertFalse(c.server.enabled, "server automation must stay disabled without rules confirmation");
    }

    @Test
    void sanitizeRestoresNullSubconfigsAndBoundsRetries() {
        ModConfig c = new ModConfig();
        c.scanner = null;
        c.controller = null;
        c.material = null;
        c.hud = null;
        c.general = null;
        c.server = null;

        assertTrue(c.sanitize());
        assertTrue(c.scanner != null && c.controller != null && c.material != null);
        assertTrue(c.hud != null && c.general != null && c.server != null);
        assertFalse(c.server.enabled);
        assertTrue(c.material.requireConfirmation);
        assertEquals("", c.server.orderTemplate);
        assertEquals("", c.server.buyTemplate);

        c.controller.maxRetries = 999;
        c.server.maxRetries = 0;
        c.sanitize();
        assertEquals(10, c.controller.maxRetries);
        assertEquals(1, c.server.maxRetries);
    }
}
