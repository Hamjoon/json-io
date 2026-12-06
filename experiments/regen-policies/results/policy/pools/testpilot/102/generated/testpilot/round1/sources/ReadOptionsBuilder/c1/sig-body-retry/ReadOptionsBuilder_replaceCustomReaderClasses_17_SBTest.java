package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceCustomReaderClasses_17_SBTest {

    @Test
    public void testReplaceCustomReaderClasses() throws Exception {
        // Create two mock JsonClassReader instances using anonymous classes
        JsonReader.JsonClassReader reader1 = new JsonReader.JsonClassReader() {
            @Override
            public Object read(JsonReader json, Class<?> type, ReadOptions options) {
                return null;
            }
        };
        JsonReader.JsonClassReader reader2 = new JsonReader.JsonClassReader() {
            @Override
            public Object read(JsonReader json, Class<?> type, ReadOptions options) {
                return null;
            }
        };

        // Initial map with one entry
        Map<Class<?>, JsonReader.JsonClassReader> initialMap = new HashMap<>();
        initialMap.put(String.class, reader1);

        // Builder and first replacement
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.replaceCustomReaderClasses(initialMap);

        // Verify that the internal map contains the initial entry
        Map<?, ?> internalMap = getInternalCustomReaderMap(builder);
        assertEquals(1, internalMap.size());
        assertTrue(internalMap.containsKey(String.class));
        assertSame(reader1, internalMap.get(String.class));

        // New map with a different entry
        Map<Class<?>, JsonReader.JsonClassReader> newMap = new HashMap<>();
        newMap.put(Integer.class, reader2);

        // Replace the custom reader classes
        builder.replaceCustomReaderClasses(newMap);

        // Verify that the internal map has been cleared and now contains only the new entry
        internalMap = getInternalCustomReaderMap(builder);
        assertEquals(1, internalMap.size());
        assertFalse(internalMap.containsKey(String.class));
        assertTrue(internalMap.containsKey(Integer.class));
        assertSame(reader2, internalMap.get(Integer.class));
    }

    /**
     * Uses reflection to obtain the private {@code customReaderClasses} map from the builder's
     * internal {@code ReadOptions} instance.
     */
    @SuppressWarnings("unchecked")
    private Map<?, ?> getInternalCustomReaderMap(ReadOptionsBuilder builder) throws Exception {
        // Access the private 'options' field of ReadOptionsBuilder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Access the private 'customReaderClasses' field of ReadOptions
        Field customMapField = options.getClass().getDeclaredField("customReaderClasses");
        customMapField.setAccessible(true);
        return (Map<?, ?>) customMapField.get(options);
    }
}
