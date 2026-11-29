package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link WriteOptionsBuilder#addPermanentWriter(Class, JsonWriter.JsonClassWriter)}.
 */
public class WriteOptionsBuilder_addPermanentWriter_6_SBTest {

    /** Simple class used as a key for the permanent writer map. */
    private static class Dummy {}

    @Test
    public void testAddPermanentWriter() throws Exception {
        // Obtain the private static BASE_WRITERS map via reflection.
        Field baseWritersField = WriteOptionsBuilder.class.getDeclaredField("BASE_WRITERS");
        baseWritersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> baseWriters =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) baseWritersField.get(null);

        // Ensure a clean state for the test key.
        baseWriters.remove(Dummy.class);

        // First writer instance.
        JsonWriter.JsonClassWriter writer1 = new JsonWriter.JsonClassWriter() {
            @Override
            public void write(Object obj, JsonWriter jsonWriter) throws IOException {
                // No‑op writer for testing.
            }
        };

        // Add the first writer and verify it is stored.
        WriteOptionsBuilder.addPermanentWriter(Dummy.class, writer1);
        assertSame("BASE_WRITERS should contain the writer just added",
                writer1, baseWriters.get(Dummy.class));

        // Second writer instance – should replace the first one.
        JsonWriter.JsonClassWriter writer2 = new JsonWriter.JsonClassWriter() {
            @Override
            public void write(Object obj, JsonWriter jsonWriter) throws IOException {
                // Different no‑op writer.
            }
        };

        WriteOptionsBuilder.addPermanentWriter(Dummy.class, writer2);
        assertSame("BASE_WRITERS should replace the previous writer with the new one",
                writer2, baseWriters.get(Dummy.class));

        // Clean up after ourselves so other tests are not affected.
        baseWriters.remove(Dummy.class);
    }
}
