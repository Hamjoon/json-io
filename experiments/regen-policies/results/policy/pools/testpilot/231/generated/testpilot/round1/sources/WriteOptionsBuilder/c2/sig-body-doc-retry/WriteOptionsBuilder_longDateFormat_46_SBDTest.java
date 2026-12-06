package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.Writers;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Date;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_longDateFormat_46_SBDTest {

    @Test
    public void testLongDateFormat() throws Exception {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – enable the long‑date format option
        builder.longDateFormat();
        WriteOptions options = builder.build();

        // Assert – the custom writer map must contain an entry for java.util.Date
        assertNotNull("WriteOptions should not be null", options);

        // WriteOptions does not expose the custom‑writers map via a public accessor,
        // so we reach in via reflection (the test lives in the same package, but the
        // field is private in the library).
        Field writersField = WriteOptions.class.getDeclaredField("customWriters");
        writersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Object> customWriters = (Map<Class<?>, Object>) writersField.get(options);

        assertNotNull("Custom writers map should not be null", customWriters);
        assertTrue("Custom writers should contain java.util.Date",
                customWriters.containsKey(Date.class));

        // The writer associated with Date must be an instance of Writers.DateAsLongWriter
        Object writer = customWriters.get(Date.class);
        assertNotNull("Writer for java.util.Date should not be null", writer);
        assertTrue("Writer for java.util.Date should be a DateAsLongWriter",
                writer instanceof Writers.DateAsLongWriter);
    }
}
