package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZoneId;
import java.lang.reflect.Field;

/**
 * Tests for {@link ReadOptionsBuilder#setZoneId(java.time.ZoneId)}.
 */
public class ReadOptionsBuilder_setZoneId_42_SBDTest {

    @Test
    public void testSetZoneId() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ZoneId expectedZone = ZoneId.of("America/New_York");

        // Act
        ReadOptionsBuilder returned = builder.setZoneId(expectedZone);

        // Assert that the fluent API returns the same builder instance
        assertSame("setZoneId should return the same builder instance", builder, returned);

        // Use reflection to inspect the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside options there is a field 'converterOptions' which holds the zoneId
        Field converterOptionsField = options.getClass().getDeclaredField("converterOptions");
        converterOptionsField.setAccessible(true);
        Object converterOptions = converterOptionsField.get(options);

        // Finally, retrieve the zoneId field from converterOptions
        Field zoneIdField = converterOptions.getClass().getDeclaredField("zoneId");
        zoneIdField.setAccessible(true);
        ZoneId actualZone = (ZoneId) zoneIdField.get(converterOptions);

        // Verify that the zoneId was correctly set
        assertEquals("ZoneId should be set correctly by setZoneId()", expectedZone, actualZone);
    }
}
