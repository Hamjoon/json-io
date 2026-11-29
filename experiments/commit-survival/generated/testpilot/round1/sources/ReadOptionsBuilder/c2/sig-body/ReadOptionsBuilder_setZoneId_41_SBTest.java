package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.time.ZoneId;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_setZoneId_41_SBTest {

    @Test
    public void testSetZoneId() throws Exception {
        // Arrange: create a builder and a known ZoneId
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ZoneId expectedZoneId = ZoneId.of("America/New_York");

        // Act: set the zone id on the builder
        builder.setZoneId(expectedZoneId);

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The 'options' object contains a 'converterOptions' field
        Field converterOptionsField = options.getClass().getDeclaredField("converterOptions");
        converterOptionsField.setAccessible(true);
        Object converterOptions = converterOptionsField.get(options);

        // Finally, the 'converterOptions' object holds the 'zoneId' field we set
        Field zoneIdField = converterOptions.getClass().getDeclaredField("zoneId");
        zoneIdField.setAccessible(true);
        ZoneId actualZoneId = (ZoneId) zoneIdField.get(converterOptions);

        // Assert: the zone id stored inside the builder matches the one we set
        assertEquals("The zoneId stored in the builder should match the one provided",
                expectedZoneId, actualZoneId);
    }
}
