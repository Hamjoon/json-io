package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.Writers;
import com.cedarsoftware.io.WriterContext;
import org.junit.Test;

import java.time.ZoneId;

import static org.junit.Assert.*;

public class ZoneIdWriterTest {

    /**
     * Verify that {@link ZoneIdWriter#extractString(Object)} returns the exact ZoneId id string
     * for a variety of standard and edge‑case zone identifiers.
     */
    @Test
    public void testExtractStringWithStandardZoneIds() {
        ZoneIdWriter writer = new ZoneIdWriter();

        // UTC – the simplest identifier
        ZoneId utc = ZoneId.of("UTC");
        assertEquals("UTC", writer.extractString(utc));

        // A region based identifier
        ZoneId newYork = ZoneId.of("America/New_York");
        assertEquals("America/New_York", writer.extractString(newYork));

        // A short offset based identifier
        ZoneId offset = ZoneId.of("+02:00");
        assertEquals("+02:00", writer.extractString(offset));

        // A long offset identifier with seconds precision
        ZoneId offsetSeconds = ZoneId.of("+05:30:45");
        assertEquals("+05:30:45", writer.extractString(offsetSeconds));
    }

    /**
     * Verify that the writer correctly handles a collection of zone ids, including those that
     * contain unusual characters such as underscores and numbers.
     */
    @Test
    public void testExtractStringWithMultipleZoneIds() {
        ZoneIdWriter writer = new ZoneIdWriter();

        String[] ids = {
                "Europe/Paris",
                "Asia/Kolkata",
                "Pacific/Honolulu",
                "Etc/GMT+12",
                "GMT0",
                "UTC-8",
                "America/Los_Angeles",
                "Australia/Sydney",
                "Africa/Cairo",
                "America/Argentina/Buenos_Aires"
        };

        for (String id : ids) {
            ZoneId zone = ZoneId.of(id);
            assertEquals("Failed for id: " + id, id, writer.extractString(zone));
        }
    }

    /**
     * Verify that passing {@code null} to {@code extractString} results in a
     * {@link NullPointerException}. The method performs an unchecked cast,
     * so the NPE is the expected behaviour.
     */
    @Test(expected = NullPointerException.class)
    public void testExtractStringWithNull() {
        ZoneIdWriter writer = new ZoneIdWriter();
        writer.extractString(null);
    }

    /**
     * Verify that passing an object that is not a {@link ZoneId} results in a
     * {@link ClassCastException}. The implementation casts the argument to
     * {@code ZoneId} without checking the type first.
     */
    @Test
    public void testExtractStringWithInvalidType() {
        ZoneIdWriter writer = new ZoneIdWriter();

        Object notAZoneId = new Object();
        try {
            writer.extractString(notAZoneId);
            fail("Expected ClassCastException when passing a non‑ZoneId object");
        } catch (ClassCastException e) {
            // expected – verify the message mentions ZoneId for clarity
            assertTrue(e.getMessage().contains("ZoneId"));
        }
    }

    /**
     * Verify that the writer can be used via its superclass reference
     * {@link Writers.PrimitiveUtf8StringWriter}. The overridden method should still
     * return the correct string.
     */
    @Test
    public void testExtractStringViaSupertypeReference() {
        Writers.PrimitiveUtf8StringWriter writer = new ZoneIdWriter();

        ZoneId zone = ZoneId.of("Europe/London");
        assertEquals("Europe/London", writer.extractString(zone));
    }
}
