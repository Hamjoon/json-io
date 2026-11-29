package com.cedarsoftware.io;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the static {@code addPermanentWriter} method of {@link WriteOptionsBuilder}.
 */
public class WriteOptionsBuilder_addPermanentWriter_7_SDTest {

    /** Simple POJO used for testing. */
    public static class Dummy { }

    @Test
    public void testAddPermanentWriter() throws Exception {
        // -----------------------------------------------------------------
        // 1. Locate the private static map that holds the permanent writers.
        // -----------------------------------------------------------------
        Field mapField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType()) && Modifier.isStatic(f.getModifiers())) {
                mapField = f;
                break;
            }
        }
        assertNotNull("Unable to locate the permanent writers map in WriteOptionsBuilder", mapField);
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> permanentMap =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) mapField.get(null);

        // Keep a copy so we can restore the original state after the test.
        Map<Class<?>, JsonWriter.JsonClassWriter> backup = new HashMap<>(permanentMap);

        try {
            // -------------------------------------------------------------
            // 2. Verify the default JSON for Dummy (no custom writer yet).
            // -------------------------------------------------------------
            WriteOptions defaultOptions = WriteOptionsBuilder.defaultWriteOptions();
            String defaultJson = JsonWriter.objectToJson(new Dummy(), defaultOptions);
            // json‑io serialises an empty bean as an empty JSON object.
            assertThat("Default serialization should be an empty JSON object",
                    defaultJson, Matchers.is("{}"));

            // -------------------------------------------------------------
            // 3. Register a permanent writer that forces a constant JSON string.
            // -------------------------------------------------------------
            JsonWriter.JsonClassWriter customWriter = new JsonWriter.JsonClassWriter() {
                @Override
                public void write(JsonWriter writer, Object obj, WriteOptions options) {
                    writer.writeString("customWriter");
                }
            };
            WriteOptionsBuilder.addPermanentWriter(Dummy.class, customWriter);

            // -------------------------------------------------------------
            // 4. The same Dummy instance should now be written using the custom writer.
            // -------------------------------------------------------------
            String customJson = JsonWriter.objectToJson(new Dummy(), defaultOptions);
            // The writer writes a JSON string literal, which appears as quoted text.
            assertThat("After adding a permanent writer, the JSON should be the custom string",
                    customJson, Matchers.is("\"customWriter\""));

            // -------------------------------------------------------------
            // 5. Ensure the writer is really stored in the permanent map.
            // -------------------------------------------------------------
            assertTrue("Permanent map must contain the Dummy class after registration",
                    permanentMap.containsKey(Dummy.class));
            assertSame("The stored writer must be the one we added",
                    customWriter, permanentMap.get(Dummy.class));
        } finally {
            // -------------------------------------------------------------
            // 6. Restore the original permanent‑writer map to avoid side effects.
            // -------------------------------------------------------------
            permanentMap.clear();
            permanentMap.putAll(backup);
        }
    }
}
