package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;

import java.util.Date;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_isoDateFormat_43_SBDTest {

    @Test
    public void testIsoDateFormat() throws Exception {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – enable ISO date format
        builder.isoDateFormat();

        // Use the reflection utilities provided by the library to reach the private
        // field that stores custom writers.  The field name in WriteOptionsBuilder is
        // "customWriters".
        AccessorFactory accessorFactory = new AccessorFactory();
        Accessor accessor = accessorFactory.createAccessor(WriteOptionsBuilder.class, "customWriters");

        // The field is a Map<Class<?>, Object> where the value is a writer implementation.
        @SuppressWarnings("unchecked")
        Map<Class<?>, Object> customWriters = (Map<Class<?>, Object>) accessor.getValue(builder);

        // Assert – the map must contain an entry for java.util.Date
        assertNotNull("customWriters map should not be null", customWriters);
        assertTrue("customWriters should contain java.util.Date after isoDateFormat()",
                customWriters.containsKey(Date.class));

        // The writer associated with Date should be an instance of Writers.DateWriter
        Object writer = customWriters.get(Date.class);
        assertNotNull("Writer for java.util.Date should not be null", writer);
        // Writers.DateWriter is a private static class; we only check its simple name.
        assertEquals("Writer for java.util.Date should be DateWriter",
                "DateWriter", writer.getClass().getSimpleName());
    }
}
