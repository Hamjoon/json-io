package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import java.time.ZoneId;
import java.lang.reflect.Field;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setZoneId_42_SBTest {

    @Test
    public void testSetZoneId() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ZoneId expectedZoneId = ZoneId.of("America/New_York");

        // Act
        builder.setZoneId(expectedZoneId);

        // Use reflection to reach the internal zoneId field
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field converterOptionsField = options.getClass().getDeclaredField("converterOptions");
        converterOptionsField.setAccessible(true);
        Object converterOptions = converterOptionsField.get(options);

        Field zoneIdField = converterOptions.getClass().getDeclaredField("zoneId");
        zoneIdField.setAccessible(true);
        ZoneId actualZoneId = (ZoneId) zoneIdField.get(converterOptions);

        // Assert
        assertEquals("The zoneId set via the builder should be stored correctly", expectedZoneId, actualZoneId);
    }
}
