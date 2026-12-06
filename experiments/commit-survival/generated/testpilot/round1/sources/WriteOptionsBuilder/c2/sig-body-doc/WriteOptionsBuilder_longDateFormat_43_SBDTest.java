package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Date;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_longDateFormat_43_SBDTest {

    @Test
    public void testLongDateFormat() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: enable the long‑date format option
        builder.longDateFormat();

        // Assert: the builder must now contain a custom writer for java.util.Date
        boolean foundDateWriter = false;

        // The internal map that holds custom writers is not part of the public API.
        // We locate it via reflection – any field of type Map that contains the Date key.
        for (Field field : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(field.getType())) {
                field.setAccessible(true);
                @SuppressWarnings("unchecked")
                Map<Object, Object> map = (Map<Object, Object>) field.get(builder);
                if (map != null && map.containsKey(Date.class)) {
                    foundDateWriter = true;
                    // Optional: verify that the writer instance is not null
                    assertNotNull("Writer for Date should not be null", map.get(Date.class));
                    break;
                }
            }
        }

        assertTrue("WriteOptionsBuilder.longDateFormat() should register a writer for java.util.Date", foundDateWriter);
    }
}
