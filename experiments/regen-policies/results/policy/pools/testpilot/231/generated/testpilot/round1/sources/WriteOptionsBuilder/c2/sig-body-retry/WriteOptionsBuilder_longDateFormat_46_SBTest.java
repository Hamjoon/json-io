package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.Writers;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Date;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_longDateFormat_46_SBTest {

    @Test
    public void testLongDateFormat() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act
        builder.longDateFormat();

        // Build the WriteOptions instance that actually holds the custom writers map
        WriteOptions options = builder.build();

        // Access the private field that holds custom writers inside WriteOptions
        Field customWritersField = WriteOptions.class.getDeclaredField("customWriters");
        customWritersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Object> customWriters = (Map<Class<?>, Object>) customWritersField.get(options);

        // Assert that the map is not null and contains an entry for java.util.Date
        assertNotNull("customWriters map should not be null", customWriters);
        assertTrue("customWriters should contain a writer for Date.class",
                customWriters.containsKey(Date.class));

        // Verify that the writer associated with Date.class is the expected DateAsLongWriter
        Object writer = customWriters.get(Date.class);
        assertNotNull("Writer for Date should not be null", writer);
        // The writer class is defined inside Writers as DateAsLongWriter
        assertEquals("Writer for Date should be DateAsLongWriter",
                Writers.DateAsLongWriter.class, writer.getClass());
    }
}
