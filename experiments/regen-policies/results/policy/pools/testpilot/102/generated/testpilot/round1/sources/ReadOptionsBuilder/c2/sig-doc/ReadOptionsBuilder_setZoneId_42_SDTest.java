package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.time.ZoneId;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setZoneId_42_SDTest {

    @Test
    public void testSetZoneId() {
        // Arrange: create a builder and a specific ZoneId
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ZoneId expectedZone = ZoneId.of("America/New_York");

        // Act: set the ZoneId and build the ReadOptions instance
        ReadOptions options = builder.setZoneId(expectedZone).create();

        // Assert: the resulting ReadOptions must contain the same ZoneId
        assertNotNull("ReadOptions should not be null", options);
        assertEquals("ZoneId should be the one that was set on the builder",
                     expectedZone, options.getZoneId());
    }
}
