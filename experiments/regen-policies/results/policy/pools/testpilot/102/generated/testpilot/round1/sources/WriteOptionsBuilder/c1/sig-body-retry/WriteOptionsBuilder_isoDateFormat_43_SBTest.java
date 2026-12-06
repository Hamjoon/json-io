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
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – enable ISO date formatting
        builder.isoDateFormat();

        // Build the WriteOptions instance so we can inspect its internal state
        WriteOptions options = builder.build();

        // Use reflection to obtain the internal map that stores custom writers.
        // In current json‑io versions the field is called "customWriters";
        // older versions used "customWrittenClasses". Keep a fallback for
        // robustness.
        Field mapField;
        try {
            mapField = WriteOptions.class.getDeclaredField("customWriters");
        } catch (NoSuchFieldException e) {
            mapField = WriteOptions.class.getDeclaredField("customWrittenClasses");
        }
        mapField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<Class<?>, Object> customWriters = (Map<Class<?>, Object>) mapField.get(options);

        // Assert that the map now contains an entry for java.util.Date
        assertTrue("custom writers should contain Date.class", customWriters.containsKey(Date.class));

        // Assert that the writer associated with Date.class is an instance of Writers.DateWriter
        Object writer = customWriters.get(Date.class);
        assertNotNull("Writer for Date.class should not be null", writer);
        assertTrue("Writer for Date.class should be a Writers.DateWriter",
                writer instanceof Writers.DateWriter);
    }
}
