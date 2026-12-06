package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import java.time.ZoneId;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setZoneId_41_SBDTest {

    @Test
    public void testSetZoneId() throws Exception {
        // Arrange – create a builder and a ZoneId to set
        ZoneId expectedZone = ZoneId.of("America/New_York");
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act – set the zone id
        ReadOptionsBuilder returned = builder.setZoneId(expectedZone);

        // Assert – the builder should be returned for chaining
        assertSame("setZoneId should return the same builder instance", builder, returned);

        // Build the ReadOptions instance
        ReadOptions options = builder.build();

        // Use reflection to reach the internal ConverterOptions.zoneId field
        Object converterOptions = getField(options, "converterOptions");
        ZoneId actualZone = (ZoneId) getField(converterOptions, "zoneId");

        // Verify that the zone id was correctly stored
        assertEquals("The zone id stored in the options must match the one set", expectedZone, actualZone);
    }

    /**
     * Helper that uses reflection to read a (possibly private) field value.
     */
    private static Object getField(Object target, String fieldName) throws Exception {
        Field field = null;
        Class<?> cls = target.getClass();
        // Walk the class hierarchy to find the field
        while (cls != null) {
            try {
                field = cls.getDeclaredField(fieldName);
                break;
            } catch (NoSuchFieldException e) {
                cls = cls.getSuperclass();
            }
        }
        assertNotNull("Field '" + fieldName + "' not found in class hierarchy of " + target.getClass(), field);
        field.setAccessible(true);
        return field.get(target);
    }
}
