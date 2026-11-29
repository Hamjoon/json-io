package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.time.ZoneId;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setZoneId_42_STest {

    @Test
    public void testSetZoneId() {
        // Arrange: create a specific ZoneId instance
        ZoneId expectedZone = ZoneId.of("America/New_York");

        // Act: configure the builder with the ZoneId and build the options
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // Verify that the fluent API returns the same builder instance
        assertSame("setZoneId should return the same builder instance", builder, builder.setZoneId(expectedZone));
        ReadOptions options = builder.build();

        // Assert: the built ReadOptions contains the ZoneId we set
        assertNotNull("ReadOptions should not be null", options);
        assertEquals("ZoneId should be the one that was set on the builder", expectedZone, options.getZoneId());
    }
}
