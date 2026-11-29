package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.time.ZoneId;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setZoneId_41_STest {

    @Test
    public void testSetZoneId() {
        // Arrange: create a builder and a specific ZoneId instance
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ZoneId expectedZone = ZoneId.of("America/New_York");

        // Act: set the ZoneId on the builder and build the ReadOptions
        ReadOptions options = builder.setZoneId(expectedZone).build();

        // Assert: the built ReadOptions must expose the same ZoneId that was set
        assertNotNull("ReadOptions should not be null", options);
        assertEquals("ZoneId set on builder should be reflected in ReadOptions",
                     expectedZone, options.getZoneId());
    }
}
