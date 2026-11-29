package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.time.ZoneId;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setZoneId_42_SDTest {

    @Test
    public void testSetZoneId() {
        // Arrange: create a specific ZoneId instance
        ZoneId expectedZone = ZoneId.of("America/New_York");

        // Act: set the zone on the builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.setZoneId(expectedZone);

        // Assert: the builder now reports the same ZoneId that was set
        // (ReadOptions itself does not expose a getZoneId() method in this version,
        //  so we verify the state via the builder before building the options.)
        assertEquals("ZoneId should be the one that was set on the builder",
                     expectedZone, builder.getZoneId());

        // Build the ReadOptions to ensure the builder can still create an instance
        ReadOptions options = builder.build();
        assertNotNull("ReadOptions should not be null", options);
    }
}
