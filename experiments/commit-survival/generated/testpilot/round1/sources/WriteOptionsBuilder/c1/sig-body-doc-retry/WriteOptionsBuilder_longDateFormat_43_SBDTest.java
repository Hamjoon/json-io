package com.cedarsoftware.io;

import com.cedarsoftware.io.Writers;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Date;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_longDateFormat_43_SBDTest {

    @Test
    public void testLongDateFormat() throws Exception {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – invoke the method under test
        WriteOptionsBuilder returned = builder.longDateFormat();

        // Assert – the method should return the same builder (fluent API)
        assertSame("longDateFormat() should return the same builder instance", builder, returned);

        // Build the WriteOptions instance so we can inspect the registered writers
        WriteOptions options = builder.build();

        // Use reflection to obtain the internal map that stores custom writers.
        // The field name in json‑io is "customWriters".  If the implementation changes,
        // we also try the historic name "customWrittenClasses".
        Field mapField;
        try {
            mapField = WriteOptions.class.getDeclaredField("customWriters");
        } catch (NoSuchFieldException e) {
            mapField = WriteOptions.class.getDeclaredField("customWrittenClasses");
        }
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Object> customMap = (Map<Class<?>, Object>) mapField.get(options);

        // The map must contain an entry for java.util.Date
        assertThat("custom writer map should contain java.util.Date",
                customMap, hasKey(Date.class));

        // The writer associated with Date must be an instance of Writers.DateAsLongWriter
        Object writer = customMap.get(Date.class);
        assertNotNull("Writer for java.util.Date must not be null", writer);
        assertThat("Writer for java.util.Date should be DateAsLongWriter",
                writer.getClass().getSimpleName(), equalTo("DateAsLongWriter"));
        // Alternatively, if the class is accessible we can use instanceof
        assertTrue("Writer should be assignable from Writers.DateAsLongWriter",
                Writers.DateAsLongWriter.class.isAssignableFrom(writer.getClass()));
    }
}
