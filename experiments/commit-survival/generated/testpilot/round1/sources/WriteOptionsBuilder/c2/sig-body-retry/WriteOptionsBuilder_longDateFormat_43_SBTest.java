package com.cedarsoftware.io;

import com.cedarsoftware.io.Writers;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Date;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_longDateFormat_43_SBTest {

    @Test
    public void testLongDateFormat() throws Exception {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – enable the long‑date format option
        builder.longDateFormat();

        // -----------------------------------------------------------------
        // Locate the internal map that stores custom writers.
        // The field is private; we try to find it by name first (the
        // implementation uses the name "customWriters"). If the name
        // changes we fall back to the first Map‑typed field.
        // -----------------------------------------------------------------
        Field customWritersField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if ("customWriters".equals(f.getName()) && Map.class.isAssignableFrom(f.getType())) {
                customWritersField = f;
                break;
            }
        }
        if (customWritersField == null) {
            // Fallback – first Map‑typed field (original test logic)
            for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
                if (Map.class.isAssignableFrom(f.getType())) {
                    customWritersField = f;
                    break;
                }
            }
        }

        assertNotNull("Could not locate the custom writers map field via reflection", customWritersField);
        customWritersField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<Class<?>, Object> customWriters = (Map<Class<?>, Object>) customWritersField.get(builder);
        assertNotNull("Custom writers map should not be null after calling longDateFormat()", customWriters);
        assertTrue("Custom writers map should contain an entry for java.util.Date", customWriters.containsKey(Date.class));

        Object writer = customWriters.get(Date.class);
        assertNotNull("Writer for java.util.Date should not be null", writer);
        assertEquals("Writer for java.util.Date should be Writers.DateAsLongWriter",
                Writers.DateAsLongWriter.class, writer.getClass());
    }
}
