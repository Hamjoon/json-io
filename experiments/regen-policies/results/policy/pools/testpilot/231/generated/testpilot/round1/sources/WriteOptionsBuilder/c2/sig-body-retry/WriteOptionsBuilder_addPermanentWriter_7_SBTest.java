package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link WriteOptionsBuilder#addPermanentWriter(Class, JsonWriter.JsonClassWriter)}.
 */
public class WriteOptionsBuilder_addPermanentWriter_7_SBTest {

    /** Simple class used as a key for the permanent writer map. */
    private static class DummyClass {}

    @Test
    public void testAddPermanentWriter() throws Exception {
        // Obtain the private static BASE_WRITERS map via reflection.
        Field baseWritersField = WriteOptionsBuilder.class.getDeclaredField("BASE_WRITERS");
        baseWritersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> baseWriters =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) baseWritersField.get(null);

        // Ensure a clean state for the test key.
        baseWriters.remove(DummyClass.class);

        // Create a dummy JsonClassWriter implementation (no‑op writer).
        JsonWriter.JsonClassWriter dummyWriter = (obj, writer, options) -> {
            // intentionally empty – we only care that the instance is stored
        };

        // Call the method under test.
        WriteOptionsBuilder.addPermanentWriter(DummyClass.class, dummyWriter);

        // Verify that the writer was added to the map.
        assertTrue("BASE_WRITERS should contain the DummyClass key after addPermanentWriter",
                baseWriters.containsKey(DummyClass.class));
        assertSame("The stored writer should be the same instance that was added",
                dummyWriter, baseWriters.get(DummyClass.class));

        // Clean up – remove the entry so other tests are not affected.
        baseWriters.remove(DummyClass.class);
    }
}
