package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.time.ZoneId;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setZoneId_42_SDTest {

    @Test
    public void testSetZoneId() throws Exception {
        // Arrange: pick a known ZoneId
        ZoneId expectedZone = ZoneId.of("America/New_York");

        // Act: create a builder, set the zone, and build the options
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.setZoneId(expectedZone);
        ReadOptions options = builder.build();

        // Assert: the built ReadOptions must contain the same ZoneId
        assertNotNull("ReadOptions should not be null", options);
        ZoneId actualZone = (ZoneId) getPrivateField(options, "zoneId");
        assertEquals("ZoneId should be the one that was set on the builder",
                     expectedZone, actualZone);
    }

    /**
     * Utility method to read a private field via reflection.
     *
     * @param target    the object from which to read the field
     * @param fieldName the name of the private field
     * @return the value of the field
     * @throws Exception if reflection fails
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        java.lang.reflect.Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(target);
    }
}
