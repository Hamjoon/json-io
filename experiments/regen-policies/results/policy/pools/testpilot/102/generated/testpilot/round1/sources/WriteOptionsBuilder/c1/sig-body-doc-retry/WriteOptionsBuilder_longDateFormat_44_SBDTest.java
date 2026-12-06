package com.cedarsoftware.io;

import com.cedarsoftware.io.Writers;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Date;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_longDateFormat_44_SBDTest {

    @Test
    public void testLongDateFormat() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: enable long‑date format
        builder.longDateFormat();

        // Build the WriteOptions instance – the custom writers are stored there,
        // not directly in the builder.
        WriteOptions options = builder.build();

        // Assert: the internal custom writer map contains an entry for java.util.Date
        Field customWritersField = WriteOptions.class.getDeclaredField("customWriters");
        customWritersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Object> customWriters = (Map<Class<?>, Object>) customWritersField.get(options);

        assertNotNull("The customWriters map should have been created", customWriters);
        assertTrue("customWriters should contain an entry for java.util.Date", customWriters.containsKey(Date.class));

        Object writer = customWriters.get(Date.class);
        assertNotNull("Writer for java.util.Date should not be null", writer);
        assertEquals("Writer for java.util.Date should be Writers.DateAsLongWriter",
                Writers.DateAsLongWriter.class, writer.getClass());
    }
}
