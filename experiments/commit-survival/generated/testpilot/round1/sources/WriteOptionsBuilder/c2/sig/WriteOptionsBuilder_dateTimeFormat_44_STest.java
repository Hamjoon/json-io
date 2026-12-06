package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class WriteOptionsBuilder_dateTimeFormat_44_STest {

    @Test
    public void testDateTimeFormat() throws Exception {
        // Arrange: create a builder and define a custom date‑time format
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        String customFormat = "yyyy-MM-dd'T'HH:mm:ss.SSSZ";

        // Act: invoke the method under test
        WriteOptionsBuilder returned = builder.dateTimeFormat(customFormat);

        // Assert: the method should be fluent (return the same builder)
        assertSame("dateTimeFormat should return the same builder instance", builder, returned);

        // Build the WriteOptions and verify that the format was stored correctly
        WriteOptions options = builder.build();

        // The WriteOptions class stores the format in a field named "dateTimeFormat".
        // Use reflection to read the value (the field may be package‑private or private).
        Field field = WriteOptions.class.getDeclaredField("dateTimeFormat");
        field.setAccessible(true);
        Object value = field.get(options);

        assertNotNull("dateTimeFormat field should not be null", value);
        assertEquals("The dateTimeFormat should match the value supplied to the builder",
                     customFormat, value);
    }
}
