package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.util.Date;
import java.util.Map;
import java.lang.reflect.Field;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_isoDateFormat_45_SBDTest {

    @Test
    public void testIsoDateFormat() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: enable ISO date format
        builder.isoDateFormat();

        // Use reflection to obtain the internal customWriters map
        Field customWritersField = WriteOptionsBuilder.class.getDeclaredField("customWriters");
        customWritersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Object> customWriters = (Map<Class<?>, Object>) customWritersField.get(builder);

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
