package com.cedarsoftware.io.writers;

import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZoneId;
import java.time.zone.ZoneRules;

/**
 * Tests for {@link ZoneIdWriter#extractString(Object)}.
 */
public class ZoneIdWriter_extractString_1_SBTest {

    /**
     * Simple concrete {@link ZoneId} implementation used for testing.
     * Only {@link #getId()} is needed for the writer; {@link #getRules()}
     * is not used and therefore throws {@link UnsupportedOperationException}.
     */
    private static final class TestZoneId extends ZoneId {
        private final String id;

        TestZoneId(String id) {
            this.id = id;
        }

        @Override
        public String getId() {
            return id;
        }

        @Override
        public ZoneRules getRules() {
            throw new UnsupportedOperationException("Not needed for this test");
        }
    }

    @Test
    public void testExtractString() {
        ZoneIdWriter writer = new ZoneIdWriter();

        // Real ZoneId – should return its ID string
        ZoneId realZone = ZoneId.of("America/New_York");
        String realResult = writer.extractString(realZone);
        assertEquals("America/New_York", realResult);

        // Custom ZoneId – verify that the writer uses getId()
        ZoneId customZone = new TestZoneId("Mock/Zone");
        String customResult = writer.extractString(customZone);
        assertEquals("Mock/Zone", customResult);

        // Passing an object that is not a ZoneId should result in a ClassCastException
        try {
            writer.extractString("not a zone");
            fail("Expected ClassCastException when passing a non‑ZoneId object");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
