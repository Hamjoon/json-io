package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentWriter_7_SBDTest {

    /** Simple class used only as a key for the permanent writer map. */
    private static final class DummyClass {}

    @Test
    public void testAddPermanentWriter() throws Exception {
        // Arrange – create a mock writer (no‑op implementation)
        JsonWriter.JsonClassWriter mockWriter = new JsonWriter.JsonClassWriter() {
            @Override
            public void write(Object obj, JsonWriter jsonWriter, WriteOptions options) throws IOException {
                // intentionally empty – we only care that the reference is stored
            }
        };

        // Act – add the permanent writer
        WriteOptionsBuilder.addPermanentWriter(DummyClass.class, mockWriter);

        // Use reflection to obtain the private static BASE_WRITERS map
        Field baseWritersField = WriteOptionsBuilder.class.getDeclaredField("BASE_WRITERS");
        baseWritersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> baseWriters =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) baseWritersField.get(null);

        // Assert – the map contains the entry we just added
        assertTrue("BASE_WRITERS should contain the DummyClass key", baseWriters.containsKey(DummyClass.class));
        assertSame("The stored writer should be the same instance that was added",
                mockWriter, baseWriters.get(DummyClass.class));

        // Clean‑up – remove the entry so other tests are not affected
        baseWriters.remove(DummyClass.class);
    }
}
