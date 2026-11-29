package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link WriteOptionsBuilder#addCustomWrittenClasses(java.util.Map)}.
 *
 * The original test accessed a non‑existent field {@code customWriters} on
 * {@link WriteOptionsBuilder}. The actual storage for custom writers lives in the
 * {@link WriteOptions} instance produced by the builder. This test now builds the
 * {@code WriteOptions} and verifies that the custom writer is correctly registered,
 * using the public {@code getCustomWriters()} accessor when available, and falling
 * back to reflection if the accessor is not present.
 */
public class WriteOptionsBuilder_addCustomWrittenClasses_31_SDTest {

    @Test
    public void testAddCustomWrittenClasses() throws Exception {
        // Arrange: create a builder and a mock JsonClassWriter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        JsonWriter.JsonClassWriter mockWriter = Mockito.mock(JsonWriter.JsonClassWriter.class);

        Map<Class<?>, JsonWriter.JsonClassWriter> customMap = new HashMap<>();
        customMap.put(String.class, mockWriter);

        // Act: add the custom map to the builder and build the WriteOptions instance
        builder.addCustomWrittenClasses(customMap);
        WriteOptions options = builder.build();

        // Assert: obtain the internal customWriters map from the WriteOptions instance
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> internalMap = null;

        // Prefer the public accessor if it exists
        try {
            internalMap = (Map<Class<?>, JsonWriter.JsonClassWriter>) options.getClass()
                    .getMethod("getCustomWriters")
                    .invoke(options);
        } catch (NoSuchMethodException ignored) {
            // No public accessor – fall back to reflection on the field
            Field field = WriteOptions.class.getDeclaredField("customWriters");
            field.setAccessible(true);
            internalMap = (Map<Class<?>, JsonWriter.JsonClassWriter>) field.get(options);
        }

        assertNotNull("Internal customWriters map should not be null", internalMap);
        assertTrue("Internal map should contain the String class key", internalMap.containsKey(String.class));
        assertSame("The writer stored in the internal map should be the mock writer",
                mockWriter, internalMap.get(String.class));
    }
}
