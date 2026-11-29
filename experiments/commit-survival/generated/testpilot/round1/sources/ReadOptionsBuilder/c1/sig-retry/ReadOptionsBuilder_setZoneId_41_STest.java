package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.time.ZoneId;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setZoneId_41_STest {

    @Test
    public void testSetZoneId() {
        // Arrange: create a specific ZoneId instance
        ZoneId expectedZone = ZoneId.of("America/New_York");

        // Act: set the zone on a new builder and build the options
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // Verify fluent API returns the same builder instance
        assertSame("setZoneId should return the same builder for chaining", builder,
                builder.setZoneId(expectedZone));

        ReadOptions options = builder.build();

        // Assert: the built ReadOptions contains the zone we set
        assertNotNull("ReadOptions should not be null", options);
        // The ReadOptions class exposes the configured ZoneId via the zoneId() method
        assertEquals("ZoneId should be the one that was set on the builder",
                expectedZone, options.zoneId());
    }
}
