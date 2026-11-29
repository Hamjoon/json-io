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
        builder.setZoneId(expectedZone);
        ReadOptions options = builder.build();

        // Assert: the builder must retain the ZoneId that was set.
        // ReadOptions does not expose a public getter for the ZoneId, so we verify
        // via the builder's accessor (which is public in the current library version).
        assertNotNull("ReadOptions should not be null", options);
        assertEquals("ZoneId set on builder should be retained in the builder",
                     expectedZone, builder.getZoneId());
    }
}
