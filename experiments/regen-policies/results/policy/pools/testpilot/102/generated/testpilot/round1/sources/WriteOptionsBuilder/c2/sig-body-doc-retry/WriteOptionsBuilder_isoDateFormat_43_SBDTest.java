package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Date;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_isoDateFormat_43_SBDTest {

    @Test
    public void testIsoDateFormat() throws Exception {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – enable ISO date formatting
        builder.isoDateFormat();

        // Build the WriteOptions instance that holds the custom writers
        WriteOptions options = builder.build();

        // Reflectively obtain the customWriters map from WriteOptions
        Field customWritersField = WriteOptions.class.getDeclaredField("customWriters");
        customWritersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Object> customWriters = (Map<Class<?>, Object>) customWritersField.get(options);

        // Assert – the map should be present and contain a Date writer
        assertNotNull("customWriters map should not be null", customWriters);
        assertTrue("customWriters should contain an entry for java.util.Date",
                customWriters.containsKey(Date.class));

        Object writer = customWriters.get(Date.class);
        assertNotNull("Writer for Date should not be null", writer);
        assertTrue("Writer for Date should be an instance of Writers.DateWriter",
                writer instanceof Writers.DateWriter);
    }
}
