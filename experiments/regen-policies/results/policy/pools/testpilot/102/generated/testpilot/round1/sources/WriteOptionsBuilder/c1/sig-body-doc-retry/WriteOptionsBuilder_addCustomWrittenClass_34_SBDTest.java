package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.lang.reflect.Field;

/**
 * Tests the {@code addCustomWrittenClass} method of {@link WriteOptionsBuilder}.
 */
public class WriteOptionsBuilder_addCustomWrittenClass_34_SBDTest {

    // Simple test class to use as a key in the custom writer map
    private static class DummyClass {}

    @Test
    public void testAddCustomWrittenClass() throws Exception {
        // Arrange: create a builder and a mock/custom writer
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // The JsonClassWriter interface in the current version of json‑io expects
        // a four‑argument write method (the extra Map argument is for future‑proofing).
        JsonWriter.JsonClassWriter customWriter = new JsonWriter.JsonClassWriter() {
            @Override
            public void write(Object obj,
                              JsonWriter writer,
                              WriteOptions options,
                              Map<String, Object> extra) {
                // No‑op implementation for testing
            }
        };

        // Act: add the custom writer and build the options
        builder.addCustomWrittenClass(DummyClass.class, customWriter);
        WriteOptions options = builder.build();

        // Assert: the internal map contains the entry we added
        Field mapField = WriteOptions.class.getDeclaredField("customWrittenClasses");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> customMap =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) mapField.get(options);

        assertNotNull("customWrittenClasses map should not be null", customMap);
        assertTrue("Map should contain the DummyClass key", customMap.containsKey(DummyClass.class));
        assertSame("The stored writer should be the same instance that was added",
                customWriter, customMap.get(DummyClass.class));
    }
}
