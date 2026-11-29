package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.time.ZoneId;
import java.lang.reflect.Field;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setZoneId_42_STest {

    @Test
    public void testSetZoneId() throws Exception {
        // Arrange: create a builder and a specific ZoneId
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ZoneId expectedZone = ZoneId.of("America/New_York");

        // Act: set the ZoneId on the builder
        ReadOptionsBuilder returnedBuilder = builder.setZoneId(expectedZone);

        // Assert: the builder returns itself (fluent API)
        assertSame("setZoneId should return the same builder instance", builder, returnedBuilder);

        // Build the ReadOptions
        ReadOptions options = builder.build();
        assertNotNull("ReadOptions should not be null", options);

        // Verify the ZoneId was stored correctly using reflection (ReadOptions has no public getter)
        Field zoneField = ReadOptions.class.getDeclaredField("zoneId");
        zoneField.setAccessible(true);
        Object actualZone = zoneField.get(options);
        assertEquals("ZoneId should be the one that was set", expectedZone, actualZone);
    }
}
