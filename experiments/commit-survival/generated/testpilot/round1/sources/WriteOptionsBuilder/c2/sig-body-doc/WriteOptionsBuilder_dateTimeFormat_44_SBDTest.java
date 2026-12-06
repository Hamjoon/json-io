package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Date;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_dateTimeFormat_44_SBDTest {

    @Test
    public void testDateTimeFormat() throws Exception {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – set a custom date‑time format
        String fmt = "yyyy/MM/dd HH:mm:ss";
        builder.dateTimeFormat(fmt);

        // Use reflection to locate the internal map that holds custom writers.
        // In json‑io the field is named "customWriters", but we fall back to any Map‑typed field.
        Field mapField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                mapField = f;
                break;
            }
        }
        assertNotNull("Could not locate a Map field inside WriteOptionsBuilder", mapField);
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Object> customWriters = (Map<Class<?>, Object>) mapField.get(builder);

        // Assert that a writer for java.util.Date has been registered
        assertTrue("Custom writer for java.util.Date should be present",
                customWriters.containsKey(Date.class));

        Object dateWriter = customWriters.get(Date.class);
        assertNotNull("Writer instance for Date must not be null", dateWriter);

        // The writer class is an inner class of WriteOptionsBuilder.Writers named DateWriter.
        // Verify the class name to be safe.
        String writerClassName = dateWriter.getClass().getSimpleName();
        assertEquals("DateWriter", writerClassName);

        // Verify that the writer stores the format we supplied.
        // The DateWriter holds a private field called "format" (String).
        Field fmtField = null;
        for (Field f : dateWriter.getClass().getDeclaredFields()) {
            if (f.getType() == String.class && "format".equals(f.getName())) {
                fmtField = f;
                break;
            }
        }
        assertNotNull("DateWriter should have a 'format' field", fmtField);
        fmtField.setAccessible(true);
        String storedFormat = (String) fmtField.get(dateWriter);
        assertEquals("The stored format must match the one supplied to dateTimeFormat()", fmt, storedFormat);
    }
}
