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

        // Assert: the internal custom writer map contains an entry for java.util.Date
        Field customWritersField = WriteOptionsBuilder.class.getDeclaredField("customWriters");
        customWritersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Object> customWriters = (Map<Class<?>, Object>) customWritersField.get(builder);

        assertNotNull("The customWriters map should have been created", customWriters);
        assertTrue("customWriters should contain an entry for java.util.Date", customWriters.containsKey(Date.class));

        Object writer = customWriters.get(Date.class);
        assertNotNull("Writer for java.util.Date should not be null", writer);
        assertEquals("Writer for java.util.Date should be Writers.DateAsLongWriter",
                Writers.DateAsLongWriter.class, writer.getClass());
    }
}
