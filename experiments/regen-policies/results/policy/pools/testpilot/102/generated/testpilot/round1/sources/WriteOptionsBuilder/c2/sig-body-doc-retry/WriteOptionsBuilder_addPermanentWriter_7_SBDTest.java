package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentWriter_7_SBDTest {

    // Simple POJO used only for the test
    public static class Dummy {}

    @Test
    public void testAddPermanentWriter() throws Exception {
        // Arrange – create a dummy writer that records invocation
        JsonWriter.JsonClassWriter dummyWriter = new JsonWriter.JsonClassWriter() {
            @Override
            public void write(Object obj,
                              JsonWriter jsonWriter,
                              WriteOptions options,
                              int depth) {
                // No‑op writer – just to have a distinct instance
            }
        };

        // Act – add the permanent writer
        WriteOptionsBuilder.addPermanentWriter(Dummy.class, dummyWriter);

        // Use reflection to obtain the private static BASE_WRITERS map
        Field baseWritersField = WriteOptionsBuilder.class.getDeclaredField("BASE_WRITERS");
        baseWritersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> baseWriters =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) baseWritersField.get(null);

        // Assert – the map now contains the entry we added
        assertTrue("BASE_WRITERS should contain Dummy.class after addPermanentWriter",
                baseWriters.containsKey(Dummy.class));
        assertSame("The writer stored in BASE_WRITERS must be the same instance that was added",
                dummyWriter, baseWriters.get(Dummy.class));

        // Clean‑up – remove the entry so other tests are not affected
        baseWriters.remove(Dummy.class);
    }
}
