package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.time.ZoneId;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setZoneId_42_SBTest {

    @Test
    public void testSetZoneId() throws Exception {
        // Arrange: create a builder and a specific ZoneId
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ZoneId expectedZone = ZoneId.of("America/New_York");

        // Act: set the zone id and build the ReadOptions instance
        Object readOptions = builder.setZoneId(expectedZone).build();

        // Assert: use reflection to verify that the internal converterOptions.zoneId was set
        // 1. Get the private field 'converterOptions' from the ReadOptions instance
        Field converterOptionsField = readOptions.getClass().getDeclaredField("converterOptions");
        converterOptionsField.setAccessible(true);
        Object converterOptions = converterOptionsField.get(readOptions);

        // 2. Get the private field 'zoneId' from the ConverterOptions instance
        Field zoneIdField = converterOptions.getClass().getDeclaredField("zoneId");
        zoneIdField.setAccessible(true);
        Object actualZone = zoneIdField.get(converterOptions);

        // 3. Verify that the zone id matches the one we set
        assertEquals("The zoneId should be set to the value provided to setZoneId()", expectedZone, actualZone);
    }
}
