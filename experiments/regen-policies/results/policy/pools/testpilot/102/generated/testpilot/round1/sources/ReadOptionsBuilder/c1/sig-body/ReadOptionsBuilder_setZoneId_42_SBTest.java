package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.time.ZoneId;
import java.lang.reflect.Field;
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
        try {
            Field zoneField = options.getClass().getDeclaredField("zoneId");
            zoneField.setAccessible(true);
            assertEquals("zoneId should be the one supplied to the builder", zone, zoneField.get(options));
        } catch (Exception e) {
            fail("Unable to reflectively read zoneId field: " + e);
        }

        // ----- null ZoneId ----------------------------------------------------
        ReadOptionsBuilder nullBuilder = new ReadOptionsBuilder();
        assertSame("setZoneId(null) should also be fluent", nullBuilder, nullBuilder.setZoneId(null));

        ReadOptions nullOptions = nullBuilder.build();
        try {
            Field nullZoneField = nullOptions.getClass().getDeclaredField("zoneId");
            nullZoneField.setAccessible(true);
            assertNull("zoneId should be null when setZoneId(null) is called", nullZoneField.get(nullOptions));
        } catch (Exception e) {
            fail("Unable to reflectively read zoneId field for null case: " + e);
        }
    }
}
