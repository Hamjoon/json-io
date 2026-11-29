package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.time.ZoneId;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setZoneId_42_STest {

    @Test
    public void testSetZoneId() {
        // Arrange: create a builder and a specific ZoneId
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ZoneId expectedZone = ZoneId.of("America/New_York");

        // Act: set the ZoneId on the builder
        ReadOptionsBuilder returnedBuilder = builder.setZoneId(expectedZone);

        // Assert: the builder returns itself (fluent API)
        assertSame("setZoneId should return the same builder instance", builder, returnedBuilder);

        // Build the ReadOptions and verify the ZoneId was stored correctly
        ReadOptions options = builder.build();
        assertNotNull("ReadOptions should not be null", options);
        assertEquals("ZoneId should be the one that was set", expectedZone, options.getZoneId());
    }
}
