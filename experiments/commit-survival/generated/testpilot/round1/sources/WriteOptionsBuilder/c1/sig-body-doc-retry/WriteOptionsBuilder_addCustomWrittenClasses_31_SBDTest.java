package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addCustomWrittenClasses_31_SBDTest {

    // Simple dummy class to use as a key in the custom writer map
    private static class Dummy {}

    @Test
    public void testAddCustomWrittenClasses() throws Exception {
        // Prepare a mock JsonClassWriter (the interface is nested inside JsonWriter)
        JsonWriter.JsonClassWriter writer = new JsonWriter.JsonClassWriter() {
            @Override
            public void write(Object obj, JsonWriter writer, WriteOptions options) {
                // no‑op implementation for testing
            }
        };

        // First map with one entry
        Map<Class<?>, JsonWriter.JsonClassWriter> firstMap = new HashMap<>();
        firstMap.put(Dummy.class, writer);

        // Build the options and add the first map
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addCustomWrittenClasses(firstMap);

        // Use reflection to obtain the internal customWrittenClasses map
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object optionsObj = optionsField.get(builder);

        // The options object is of type WriteOptions (private class). Access its customWrittenClasses field.
        Field customMapField = optionsObj.getClass().getDeclaredField("customWrittenClasses");
        customMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> internalMap =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) customMapField.get(optionsObj);

        // Verify that the map contains the entry we added
        assertNotNull("Internal customWrittenClasses map should not be null", internalMap);
        assertEquals("Map should contain exactly one entry after first addition", 1, internalMap.size());
        assertTrue("Map should contain Dummy.class as a key", internalMap.containsKey(Dummy.class));
        assertSame("Stored writer should be the same instance we supplied", writer, internalMap.get(Dummy.class));

        // Add a second map to ensure merging works
        class AnotherDummy {}
        JsonWriter.JsonClassWriter anotherWriter = new JsonWriter.JsonClassWriter() {
            @Override
            public void write(Object obj, JsonWriter writer, WriteOptions options) {
                // no‑op
            }
        };
        Map<Class<?>, JsonWriter.JsonClassWriter> secondMap = new HashMap<>();
        secondMap.put(AnotherDummy.class, anotherWriter);

        builder.addCustomWrittenClasses(secondMap);

        // Re‑fetch the internal map (same reference, but we read again for clarity)
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> mergedMap =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) customMapField.get(optionsObj);

        // Verify both entries are present
        assertEquals("Map should contain two entries after merging", 2, mergedMap.size());
        assertTrue("Map should contain AnotherDummy.class as a key", mergedMap.containsKey(AnotherDummy.class));
        assertSame("Stored writer for AnotherDummy should be the same instance we supplied",
                anotherWriter, mergedMap.get(AnotherDummy.class));
    }
}
