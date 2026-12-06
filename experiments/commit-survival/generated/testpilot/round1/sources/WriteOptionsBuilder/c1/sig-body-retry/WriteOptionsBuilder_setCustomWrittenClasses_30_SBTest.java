package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_setCustomWrittenClasses_30_SBTest {

    @Test
    public void testSetCustomWrittenClasses() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a builder and set an initial custom writer map
        // -----------------------------------------------------------------
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        Map<Class<?>, JsonWriter.JsonClassWriter> firstMap = new HashMap<>();
        firstMap.put(String.class, new JsonWriter.JsonClassWriter() {
            @Override
            public void write(Object obj, JsonWriter writer, WriteOptions options) {
                // dummy writer – does nothing
            }
        });
        builder.setCustomWrittenClasses(firstMap);

        // -----------------------------------------------------------------
        // Act – set a second map, which should replace the first one
        // -----------------------------------------------------------------
        Map<Class<?>, JsonWriter.JsonClassWriter> secondMap = new HashMap<>();
        secondMap.put(Integer.class, new JsonWriter.JsonClassWriter() {
            @Override
            public void write(Object obj, JsonWriter writer, WriteOptions options) {
                // another dummy writer
            }
        });
        builder.setCustomWrittenClasses(secondMap);

        // -----------------------------------------------------------------
        // Assert – the internal customWrittenClasses map contains ONLY the
        // second entry and the first entry has been cleared.
        // -----------------------------------------------------------------
        // The WriteOptionsBuilder holds a private field named "options"
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The options object (WriteOptions) holds a private field named
        // "customWrittenClasses"
        Field customMapField = options.getClass().getDeclaredField("customWrittenClasses");
        customMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> internalMap =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) customMapField.get(options);

        // Verify that the map now contains exactly one entry: Integer.class
        assertEquals("customWrittenClasses should contain exactly one entry after replacement",
                1, internalMap.size());
        assertTrue("customWrittenClasses should contain Integer.class",
                internalMap.containsKey(Integer.class));
        assertFalse("customWrittenClasses should no longer contain String.class",
                internalMap.containsKey(String.class));
    }
}
