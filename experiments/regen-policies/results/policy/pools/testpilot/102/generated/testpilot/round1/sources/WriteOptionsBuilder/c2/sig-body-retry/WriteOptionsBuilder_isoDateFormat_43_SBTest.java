package com.cedarsoftware.io;

import com.cedarsoftware.io.Writers;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Date;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_isoDateFormat_43_SBTest {

    @Test
    public void testIsoDateFormat() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: enable ISO date format
        builder.isoDateFormat();

        // --------------------------------------------------------------
        // Locate the internal map that stores custom writers.
        // In json‑io the field is called "customWriters", but we keep a
        // fallback that picks the first Map‑typed field if the name changes.
        // --------------------------------------------------------------
        Field mapField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                if ("customWriters".equals(f.getName())) {
                    mapField = f;
                    break;
                }
                // remember the first Map field as a fallback
                if (mapField == null) {
                    mapField = f;
                }
            }
        }
        assertNotNull("Could not locate the internal Map that stores custom writers", mapField);
        mapField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<Class<?>, Object> writerMap = (Map<Class<?>, Object>) mapField.get(builder);
        assertNotNull("Custom writer map should not be null after isoDateFormat()", writerMap);
        assertTrue("Custom writer map should contain an entry for java.util.Date",
                writerMap.containsKey(Date.class));

        Object writer = writerMap.get(Date.class);
        assertNotNull("Writer for java.util.Date should not be null", writer);
        // The writer registered by isoDateFormat() must be an instance of Writers.DateWriter
        assertTrue("Writer for java.util.Date should be an instance of Writers.DateWriter",
                writer instanceof Writers.DateWriter);
    }
}
