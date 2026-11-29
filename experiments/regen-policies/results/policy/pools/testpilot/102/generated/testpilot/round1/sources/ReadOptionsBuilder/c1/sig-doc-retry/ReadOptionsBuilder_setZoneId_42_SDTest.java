package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.time.ZoneId;
import java.lang.reflect.Field;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setZoneId_42_SDTest {

    /**
     * Helper that extracts the {@code zoneId} field from a {@link ReadOptions}
     * instance via reflection. This avoids a direct call to a non‑existent
     * {@code getZoneId()} accessor, which is not present in the version of
     * json‑io used for this test suite.
     */
    private static ZoneId getZoneIdViaReflection(ReadOptions options) throws Exception {
        Field f = ReadOptions.class.getDeclaredField("zoneId");
        f.setAccessible(true);
        return (ZoneId) f.get(options);
    }

    @Test
    public void testSetZoneId() throws Exception {
        // Test that a non‑null ZoneId is stored correctly
        ZoneId utc = ZoneId.of("UTC");
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.setZoneId(utc);
        ReadOptions options = builder.build();

        assertNotNull("Options should not be null", options);
        assertEquals("ZoneId should be the one that was set", utc, getZoneIdViaReflection(options));

        // Test that setting a null ZoneId results in a null value in the built options
        ReadOptionsBuilder nullBuilder = new ReadOptionsBuilder();
        nullBuilder.setZoneId(null);
        ReadOptions nullOptions = nullBuilder.build();

        assertNotNull("Options should not be null even when ZoneId is null", nullOptions);
        assertNull("ZoneId should be null when set to null", getZoneIdViaReflection(nullOptions));
    }
}
