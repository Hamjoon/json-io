package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.time.ZoneId;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_setZoneId_42_SBTest {

    @Test
    public void testSetZoneId() throws Exception {
        // Arrange
        ZoneId expectedZone = ZoneId.of("America/New_York");
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act
        builder.setZoneId(expectedZone);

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
        ZoneId actualZone = (ZoneId) zoneIdField.get(converterOptions);

        // Assert
        assertEquals("The zoneId set via the builder should be stored correctly", expectedZone, actualZone);
    }
}
