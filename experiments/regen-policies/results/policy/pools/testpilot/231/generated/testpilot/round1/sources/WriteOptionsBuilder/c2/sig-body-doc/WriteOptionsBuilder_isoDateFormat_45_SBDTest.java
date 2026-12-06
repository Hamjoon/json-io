package com.cedarsoftware.io;

import com.cedarsoftware.io.Writers;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Date;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_isoDateFormat_45_SBDTest {

    @Test
    public void testIsoDateFormat() throws Exception {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – invoke the method under test
        WriteOptionsBuilder returned = builder.isoDateFormat();

        // Assert – the method should return the same builder (fluent API)
        assertSame("isoDateFormat should return the same builder instance for chaining", builder, returned);

        // Use reflection to obtain the internal map that stores custom writers.
        // The field name is inferred from the source comment (addCustomWrittenClass) – it is typically called
        // 'customWriters' or similar.  We search for a Map field if the exact name is not present.
        Field mapField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                mapField = f;
                break;
            }
        }
        assertNotNull("Could not locate the internal Map field that holds custom writers", mapField);
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Object> customWriters = (Map<Class<?>, Object>) mapField.get(builder);
        assertNotNull("Custom writers map should not be null after isoDateFormat()", customWriters);

        // Verify that a writer for java.util.Date has been registered
        assertTrue("Custom writers should contain an entry for java.util.Date",
                customWriters.containsKey(Date.class));

        Object writer = customWriters.get(Date.class);
        assertNotNull("Writer for java.util.Date should not be null", writer);
        assertEquals("Writer for java.util.Date should be an instance of Writers.DateWriter",
                Writers.DateWriter.class, writer.getClass());
    }
}
