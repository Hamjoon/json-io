package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.util.Date;
import java.util.Map;
import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_longDateFormat_43_SBTest {

    @Test
    public void testLongDateFormat() throws Exception {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – enable the long‑date format option
        builder.longDateFormat();

        // Build the WriteOptions instance that holds the internal state
        WriteOptions options = builder.build();

        // Use reflection to obtain the internal map that stores custom writers.
        // The field lives in WriteOptions, not in the builder.
        Field customWritersField = WriteOptions.class.getDeclaredField("customWriters");
        customWritersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Object> customWriters = (Map<Class<?>, Object>) customWritersField.get(options);

        // Assert – the map must contain an entry for java.util.Date
        assertNotNull("customWriters map should not be null", customWriters);
        assertTrue("customWriters should contain Date.class as a key", customWriters.containsKey(Date.class));

        // Retrieve the writer that was registered for Date
        Object writer = customWriters.get(Date.class);
        assertNotNull("Writer for Date should not be null", writer);

        // The writer class is expected to be Writers.DateAsLongWriter.
        // We verify this by checking the simple class name (avoids needing a direct import).
        String writerClassName = writer.getClass().getSimpleName();
        assertThat("Writer for Date should be DateAsLongWriter", writerClassName, equalTo("DateAsLongWriter"));
    }
}
