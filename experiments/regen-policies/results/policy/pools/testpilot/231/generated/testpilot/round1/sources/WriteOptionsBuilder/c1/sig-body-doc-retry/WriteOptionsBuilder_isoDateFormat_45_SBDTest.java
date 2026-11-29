package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.util.Date;
import java.util.Map;
import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_isoDateFormat_45_SBDTest {

    @Test
    public void testIsoDateFormat() throws Exception {
        // Arrange: create a fresh builder and enable ISO date format
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.isoDateFormat();

        // Build the WriteOptions instance – the custom writers are stored there,
        // not directly in the builder.
        WriteOptions options = builder.build();

        // Use reflection to obtain the internal customWriters map from WriteOptions
        Field customWritersField = WriteOptions.class.getDeclaredField("customWriters");
        customWritersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Object> customWriters = (Map<Class<?>, Object>) customWritersField.get(options);

        // Assert: the map contains an entry for java.util.Date
        assertThat("customWriters should contain java.util.Date after isoDateFormat()",
                   customWriters, hasKey(Date.class));

        // Assert: the writer associated with Date is the expected DateWriter implementation
        Object dateWriter = customWriters.get(Date.class);
        assertNotNull("Date writer should not be null", dateWriter);
        // The writer class is an inner class of Writers named DateWriter
        String writerClassName = dateWriter.getClass().getSimpleName();
        assertThat("Writer for Date should be DateWriter", writerClassName, equalTo("DateWriter"));
    }
}
