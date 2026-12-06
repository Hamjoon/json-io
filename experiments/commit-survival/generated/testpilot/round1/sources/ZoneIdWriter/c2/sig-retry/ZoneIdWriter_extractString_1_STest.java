package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.writers.ZoneIdWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZoneId;

public class ZoneIdWriter_extractString_1_STest {

    @Test
    public void testExtractString() {
        ZoneIdWriter writer = new ZoneIdWriter();

        // Test with a valid ZoneId instance
        ZoneId zone = ZoneId.of("Europe/Paris");
        String extracted = writer.extractString(zone);
        assertEquals("Europe/Paris", extracted);

        // Test with null input – should throw NullPointerException
        assertThrows(NullPointerException.class, () -> writer.extractString(null));
    }
}
