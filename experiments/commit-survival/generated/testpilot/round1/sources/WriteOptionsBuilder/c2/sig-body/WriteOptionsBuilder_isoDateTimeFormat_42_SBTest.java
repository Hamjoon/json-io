package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_isoDateTimeFormat_42_SBTest {

    @Test
    public void testIsoDateTimeFormat() throws Exception {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – invoke the method under test
        builder.isoDateTimeFormat();

        // Assert – the internal dateTimeFormat field must be set to the ISO constant
        String actualFormat = (String) getField(builder, "dateTimeFormat");
        String expectedFormat = (String) getStaticField(WriteOptionsBuilder.class, "ISO_DATE_TIME_FORMAT");

        assertEquals("isoDateTimeFormat() should set the dateTimeFormat to the ISO constant",
                expectedFormat, actualFormat);
    }

    /**
     * Helper that reads a (possibly private) instance field via reflection.
     */
    private static Object getField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    /**
     * Helper that reads a (possibly private) static field via reflection.
     */
    private static Object getStaticField(Class<?> clazz, String fieldName) throws Exception {
        Field f = clazz.getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(null);
    }
}
