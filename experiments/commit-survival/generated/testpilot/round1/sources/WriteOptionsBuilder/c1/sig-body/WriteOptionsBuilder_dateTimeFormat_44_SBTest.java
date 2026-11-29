package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Date;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_dateTimeFormat_44_SBTest {

    @Test
    public void testDateTimeFormat() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        String fmt = "yyyy-MM-dd";

        // Act
        builder.dateTimeFormat(fmt);

        // Use reflection to obtain the private map that holds custom writers.
        // The field name in the current json‑io source is "customWriters".
        Field mapField = null;
        Class<?> cls = builder.getClass();
        while (cls != null) {
            try {
                mapField = cls.getDeclaredField("customWriters");
                break;
            } catch (NoSuchFieldException e) {
                // try the alternative name used in older versions
                try {
                    mapField = cls.getDeclaredField("customWrittenClasses");
                    break;
                } catch (NoSuchFieldException ignored) {
                    // continue searching in superclass (if any)
                    cls = cls.getSuperclass();
                }
            }
        }
        assertNotNull("Could not locate the custom writers map field", mapField);
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Object> customMap = (Map<Class<?>, Object>) mapField.get(builder);

        // Assert that a writer for java.util.Date has been registered
        assertTrue("Custom writer for Date should be present", customMap.containsKey(Date.class));

        Object writer = customMap.get(Date.class);
        assertNotNull("Writer instance for Date must not be null", writer);

        // The writer class is Writers$DateWriter – verify its simple name
        String writerClassName = writer.getClass().getSimpleName();
        assertEquals("DateWriter", writerClassName);

        // Verify that the writer holds the format we supplied
        Field fmtField = writer.getClass().getDeclaredField("format");
        fmtField.setAccessible(true);
        String actualFmt = (String) fmtField.get(writer);
        assertEquals("Writer should store the supplied date format", fmt, actualFmt);
    }
}
