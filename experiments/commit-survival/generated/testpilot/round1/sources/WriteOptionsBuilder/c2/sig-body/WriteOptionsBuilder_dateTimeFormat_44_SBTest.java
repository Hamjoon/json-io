package com.cedarsoftware.io;

import com.cedarsoftware.io.Writers;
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
        String format = "yyyy-MM-dd HH:mm:ss";

        // Act
        builder.dateTimeFormat(format);

        // Use reflection to obtain the internal map that holds custom writers.
        // The field name in the actual library is "customWrittenClassMap".
        // If the name changes, we fall back to the first Map field we find.
        Field mapField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                // Prefer the field that is named as we expect.
                if ("customWrittenClassMap".equals(f.getName())) {
                    mapField = f;
                    break;
                }
                // Otherwise keep the first candidate.
                if (mapField == null) {
                    mapField = f;
                }
            }
        }
        assertNotNull("Could not locate the internal custom writer map", mapField);
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Object> customMap = (Map<Class<?>, Object>) mapField.get(builder);

        // Verify that a writer for java.util.Date has been registered.
        assertTrue("Custom writer map should contain Date.class", customMap.containsKey(Date.class));

        Object writer = customMap.get(Date.class);
        assertNotNull("Writer for Date.class should not be null", writer);
        // The writer should be an instance of Writers.DateWriter.
        assertTrue("Writer should be an instance of Writers.DateWriter",
                writer instanceof Writers.DateWriter);

        // Verify that the writer holds the format we supplied.
        // Writers.DateWriter has a private field named "format".
        Field formatField = writer.getClass().getDeclaredField("format");
        formatField.setAccessible(true);
        String actualFormat = (String) formatField.get(writer);
        assertEquals("The format stored in the DateWriter should match the supplied format",
                format, actualFormat);
    }
}
