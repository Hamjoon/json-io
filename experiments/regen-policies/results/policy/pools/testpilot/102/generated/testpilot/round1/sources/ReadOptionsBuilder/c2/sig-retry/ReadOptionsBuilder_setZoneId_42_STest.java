package com.cedarsoftware.io;

import com.cedarsoftware.util.io.ReadOptionsBuilder;
import com.cedarsoftware.util.io.ReadOptions;
import java.time.ZoneId;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setZoneId_42_STest {

    @Test
    public void testSetZoneId() {
        // Arrange – a specific ZoneId instance
        ZoneId expectedZone = ZoneId.of("America/New_York");

        // Act – set the zone on a fresh builder and build the options
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.setZoneId(expectedZone);
        ReadOptions options = builder.build();

        // Assert – the built options expose the same ZoneId
        assertNotNull("ReadOptions should not be null", options);
        assertEquals("ZoneId should be the one that was set", expectedZone, options.getZoneId());

        // Act – set a null ZoneId and rebuild
        builder.setZoneId(null);
        ReadOptions nullOptions = builder.build();

        // Assert – the ZoneId in the options is now null
        assertNull("ZoneId should be null after setting null", nullOptions.getZoneId());
    }
}
