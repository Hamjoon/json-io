package com.cedarsoftware.io.writers;

import java.time.ZoneId;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ZoneIdWriterTest {

    /** 
     * Typical case – a well‑known IANA time‑zone identifier.
     * The writer should return exactly the same string that ZoneId#getId()
     * provides.
     */
    @Test
    public void extractString_returnsId_forStandardZone() {
        ZoneIdWriter writer = new ZoneIdWriter();
        ZoneId zone = ZoneId.of("America/New_York");
        String result = writer.extractString(zone);
        assertEquals("America/New_York", result);
    }

    /** 
     * Edge case – UTC can be represented as "UTC" or as the offset "Z".
     * Both are valid IDs; the writer must return whatever ZoneId#getId()
     * supplies.
     */
    @Test
    public void extractString_returnsId_forUtcZone() {
        ZoneIdWriter writer = new ZoneIdWriter();
        ZoneId utc = ZoneId.of("UTC");
        String result = writer.extractString(utc);
        // ZoneId.of("UTC") yields "UTC", but some JDKs may normalise to "Z".
        assertThat(result, anyOf(is("UTC"), is("Z")));
    }

    /** 
     * Error scenario – passing {@code null} should result in a
     * {@link NullPointerException} because the implementation dereferences
     * the casted object.
     */
    @Test(expected = NullPointerException.class)
    public void extractString_throws_NullPointerException_whenNull() {
        ZoneIdWriter writer = new ZoneIdWriter();
        writer.extractString(null);
    }

    /** 
     * Error scenario – passing an object that is not a {@link ZoneId}
     * must cause a {@link ClassCastException} (the explicit cast in the
     * implementation will fail).
     */
    @Test(expected = ClassCastException.class)
    public void extractString_throws_ClassCastException_whenNotZoneId() {
        ZoneIdWriter writer = new ZoneIdWriter();
        writer.extractString("I am not a ZoneId");
    }
}
