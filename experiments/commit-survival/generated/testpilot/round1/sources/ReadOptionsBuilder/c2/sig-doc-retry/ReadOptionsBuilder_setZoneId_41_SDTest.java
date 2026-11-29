package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.time.ZoneId;
import java.lang.reflect.Field;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setZoneId_41_SDTest {

    @Test
    public void testSetZoneId() throws Exception {
        // Arrange – create a specific ZoneId instance
        ZoneId expectedZone = ZoneId.of("America/New_York");

        // Act – create a builder, set the zone, and build the options
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Verify that the setter returns the same builder instance for fluent chaining
        assertSame("setZoneId should return the same builder for chaining",
                   builder, builder.setZoneId(expectedZone));

        ReadOptions options = builder.build();

        // Assert – the built ReadOptions must contain the zone we set
        assertNotNull("ReadOptions should not be null after build()", options);

        // The ReadOptions class does not expose a public getZoneId() method in the
        // version used for this test, so we obtain the value via reflection.
        Field zoneField = options.getClass().getDeclaredField("zoneId");
        zoneField.setAccessible(true);
        Object actualZone = zoneField.get(options);

        assertEquals("ZoneId stored in ReadOptions must match the one set on the builder",
                     expectedZone, actualZone);
    }
}
