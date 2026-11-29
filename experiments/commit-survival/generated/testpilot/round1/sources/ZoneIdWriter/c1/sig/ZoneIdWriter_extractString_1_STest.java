package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.writers.ZoneIdWriter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.ZoneId;

public class ZoneIdWriter_extractString_1_STest {

    @Test
    public void testExtractString() {
        // Arrange
        ZoneIdWriter writer = new ZoneIdWriter();
        ZoneId zone = ZoneId.of("Europe/Paris");

        // Act
        String extracted = writer.extractString(zone);

        // Assert
        assertEquals("Europe/Paris", extracted);
    }
}
