package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.time.ZoneId;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_setZoneId_41_SBTest {

    @Test
    public void testSetZoneId() throws Exception {
        // Arrange: create a specific ZoneId
        ZoneId expectedZone = ZoneId.of("America/New_York");

        // Act: build the options and set the zone id
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.setZoneId(expectedZone);

        // Verify that the fluent API returns the same builder instance
        assertSame("setZoneId should return the same builder instance", builder, returned);

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object readOptions = optionsField.get(builder);

        // Inside ReadOptions there is a 'converterOptions' field
        Field converterOptionsField = readOptions.getClass().getDeclaredField("converterOptions");
        converterOptionsField.setAccessible(true);
        Object converterOptions = converterOptionsField.get(readOptions);

        // Finally, the ConverterOptions holds the ZoneId in a field named 'zoneId'
        Field zoneIdField = converterOptions.getClass().getDeclaredField("zoneId");
        zoneIdField.setAccessible(true);
        ZoneId actualZone = (ZoneId) zoneIdField.get(converterOptions);

        // Assert that the zone id was correctly stored
        assertEquals("The zoneId set via the builder should be stored in the options", expectedZone, actualZone);
    }
}
