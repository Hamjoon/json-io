package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.time.ZoneId;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setZoneId_42_SBDTest {

    @Test
    public void testSetZoneId() throws Exception {
        // Arrange
        ZoneId expectedZoneId = ZoneId.of("UTC");
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act
        builder.setZoneId(expectedZoneId);

        // Use reflection to reach the internal options object
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The options object should have a field named "converterOptions"
        Field converterOptionsField = options.getClass().getDeclaredField("converterOptions");
        converterOptionsField.setAccessible(true);
        Object converterOptions = converterOptionsField.get(options);

        // The converterOptions object should have a field named "zoneId"
        Field zoneIdField = converterOptions.getClass().getDeclaredField("zoneId");
        zoneIdField.setAccessible(true);
        Object actualZoneId = zoneIdField.get(converterOptions);

        // Assert
        assertSame("The zoneId set in the builder should be stored in the options", expectedZoneId, actualZoneId);
    }
}
