package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.time.ZoneId;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setZoneId_42_SDTest {

    @Test
    public void testSetZoneId() {
        // Test that a non‑null ZoneId is stored correctly
        ZoneId utc = ZoneId.of("UTC");
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.setZoneId(utc);
        ReadOptions options = builder.build();
        assertNotNull("Options should not be null", options);
        assertEquals("ZoneId should be the one that was set", utc, options.getZoneId());

        // Test that setting a null ZoneId results in a null value in the built options
        ReadOptionsBuilder nullBuilder = new ReadOptionsBuilder();
        nullBuilder.setZoneId(null);
        ReadOptions nullOptions = nullBuilder.build();
        assertNotNull("Options should not be null even when ZoneId is null", nullOptions);
        assertNull("ZoneId should be null when set to null", nullOptions.getZoneId());
    }
}
