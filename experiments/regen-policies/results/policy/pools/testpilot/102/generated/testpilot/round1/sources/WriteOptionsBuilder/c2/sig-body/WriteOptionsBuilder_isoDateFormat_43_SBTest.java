package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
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

        // Assert: the builder must have registered a writer for java.util.Date
        // The internal storage is a private Map; locate it via reflection.
        Field mapField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                // Heuristic: the first Map field is the custom writer registry
                mapField = f;
                break;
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
        assertEquals("Writer for java.util.Date should be Writers.DateWriter",
                Writers.DateWriter.class, writer.getClass());
    }
}
