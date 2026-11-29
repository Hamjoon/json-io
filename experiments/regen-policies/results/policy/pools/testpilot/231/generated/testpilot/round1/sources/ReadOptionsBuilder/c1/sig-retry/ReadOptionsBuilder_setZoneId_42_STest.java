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
        // Arrange – create a builder and a specific ZoneId
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ZoneId expectedZone = ZoneId.of("America/New_York");

        // Act – set the zone and capture the returned builder (fluent API)
        ReadOptionsBuilder returnedBuilder = builder.setZoneId(expectedZone);

        // Assert – the builder should be returned (method chaining)
        assertSame("setZoneId should return the same builder instance for chaining",
                   builder, returnedBuilder);

        // Build the ReadOptions and verify the zone is stored correctly
        ReadOptions options = builder.build();
        assertNotNull("ReadOptions should not be null after build()", options);

        // Use reflection to obtain the zoneId stored inside ReadOptions
        Field zoneField = options.getClass().getDeclaredField("zoneId");
        zoneField.setAccessible(true);
        ZoneId actualZone = (ZoneId) zoneField.get(options);

        assertEquals("The zoneId set on the builder must be present in the built ReadOptions",
                     expectedZone, actualZone);
    }
}
