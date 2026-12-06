package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentWriter_7_SBTest {

    // Simple dummy class used as a key for the writer map
    private static class Dummy {}

    @Test
    public void testAddPermanentWriter() throws Exception {
        // Arrange – obtain the internal BASE_WRITERS map via reflection
        Map<Class<?>, JsonWriter.JsonClassWriter> baseWriters = getBaseWritersMap();

        // Ensure a clean state for the test key
        Class<?> key = Dummy.class;
        baseWriters.remove(key);

        // Create a simple writer implementation (no‑op is sufficient for the test)
        JsonWriter.JsonClassWriter writer = new JsonWriter.JsonClassWriter() {
            @Override
            public void write(Object obj, JsonWriter jsonWriter, WriteOptions options) {
                // no‑op – the test only cares that the same instance is stored
            }
        };

        // Act – register the writer permanently
        WriteOptionsBuilder.addPermanentWriter(key, writer);

        // Assert – the map now contains the entry and the stored writer is the same instance
        assertTrue("BASE_WRITERS should contain the key after registration", baseWriters.containsKey(key));
        assertSame("Stored writer should be the same instance that was registered", writer, baseWriters.get(key));

        // Clean‑up – remove the test entry so other tests are not affected
        baseWriters.remove(key);
    }

    /**
     * Uses reflection to obtain the private static {@code BASE_WRITERS} map from {@link WriteOptionsBuilder}.
     *
     * @return the internal map used by WriteOptionsBuilder to store permanent writers
     * @throws Exception if the field cannot be accessed
     */
    @SuppressWarnings("unchecked")
    private static Map<Class<?>, JsonWriter.JsonClassWriter> getBaseWritersMap() throws Exception {
        Field field = WriteOptionsBuilder.class.getDeclaredField("BASE_WRITERS");
        field.setAccessible(true);
        return (Map<Class<?>, JsonWriter.JsonClassWriter>) field.get(null);
    }
}
