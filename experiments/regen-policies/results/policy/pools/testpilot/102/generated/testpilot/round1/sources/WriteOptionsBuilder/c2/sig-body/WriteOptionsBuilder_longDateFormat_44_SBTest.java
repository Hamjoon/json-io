package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Date;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_longDateFormat_44_SBTest {

    @Test
    public void testLongDateFormat() throws Exception {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – enable the long‑date format
        builder.longDateFormat();

        // Assert – locate the internal map that holds custom writers
        Field customWritersField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                // Heuristic: the first Map field is the custom‑writers map
                customWritersField = f;
                break;
            }
        }
        assertNotNull("Unable to locate the custom writers map inside WriteOptionsBuilder", customWritersField);
        customWritersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Object> customWriters = (Map<Class<?>, Object>) customWritersField.get(builder);
        assertNotNull("Custom writers map should not be null after calling longDateFormat()", customWriters);

        // The map must contain an entry for java.util.Date
        assertTrue("Custom writers map should contain a writer for java.util.Date",
                customWriters.containsKey(Date.class));

        // The writer associated with Date should be the DateAsLongWriter implementation
        Object writer = customWriters.get(Date.class);
        assertNotNull("Writer for java.util.Date should not be null", writer);
        String writerClassName = writer.getClass().getSimpleName();
        assertTrue("Writer for java.util.Date should be a DateAsLongWriter (found: " + writerClassName + ")",
                writerClassName.contains("DateAsLongWriter"));
    }
}
