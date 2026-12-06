package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Date;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_longDateFormat_46_SBDTest {

    @Test
    public void testLongDateFormat() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: enable the long‑date format option
        builder.longDateFormat();

        // Build the WriteOptions instance – the custom writers are stored there,
        // not directly in the builder.
        WriteOptions options = builder.build();

        // The map is private, so we reach in via reflection.
        Field mapField = WriteOptions.class.getDeclaredField("customWriters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Object> customWriters = (Map<Class<?>, Object>) mapField.get(options);

        // Assert: the internal custom‑writer map now contains an entry for java.util.Date
        assertNotNull("customWriters map should not be null", customWriters);
        assertTrue("customWriters should contain java.util.Date",
                customWriters.containsKey(Date.class));

        Object writer = customWriters.get(Date.class);
        assertNotNull("Writer for java.util.Date should not be null", writer);
        assertEquals("Writer should be an instance of Writers.DateAsLongWriter",
                Writers.DateAsLongWriter.class, writer.getClass());
    }
}
