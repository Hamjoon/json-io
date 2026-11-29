package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.time.ZoneId;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setZoneId_42_SBTest {

    @Test
    public void testSetZoneId() {
        // ----- non‑null ZoneId -------------------------------------------------
        ZoneId zone = ZoneId.of("America/New_York");
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // the method must be fluent – it returns the same builder instance
        assertSame("setZoneId should return the same builder", builder, builder.setZoneId(zone));

        // build the options and verify the zoneId was stored
        ReadOptions options = builder.build();
        assertEquals("zoneId should be the one supplied to the builder", zone, options.getZoneId());

        // ----- null ZoneId ----------------------------------------------------
        ReadOptionsBuilder nullBuilder = new ReadOptionsBuilder();
        assertSame("setZoneId(null) should also be fluent", nullBuilder, nullBuilder.setZoneId(null));

        ReadOptions nullOptions = nullBuilder.build();
        assertNull("zoneId should be null when setZoneId(null) is called", nullOptions.getZoneId());
    }
}
