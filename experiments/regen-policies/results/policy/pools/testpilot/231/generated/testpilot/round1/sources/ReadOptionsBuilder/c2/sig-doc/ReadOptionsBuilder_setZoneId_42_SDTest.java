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

        // Act: set the zone on the builder and build the ReadOptions
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.setZoneId(expectedZone);
        ReadOptions options = builder.build();

        // Assert: the built options contain the same ZoneId that was set
        assertNotNull("ReadOptions should not be null", options);
        assertEquals("ZoneId should be the one that was set on the builder",
                     expectedZone, options.getZoneId());
    }
}
