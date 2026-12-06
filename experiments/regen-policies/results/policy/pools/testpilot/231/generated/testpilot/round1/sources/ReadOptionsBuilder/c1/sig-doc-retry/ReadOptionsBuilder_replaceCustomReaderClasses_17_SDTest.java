package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceCustomReaderClasses_17_SDTest {

    // Dummy classes used as keys in the custom‑reader map
    private static class DummyA {}
    private static class DummyB {}

    // Simple stub implementation of JsonReader.JsonClassReader
    private static final JsonReader.JsonClassReader STUB_READER = new JsonReader.JsonClassReader() {
        @Override
        public Object read(JsonReader reader, Object json) {
            // No‑op stub – returns null
            return null;
        }
    };

    @Test
    public void testReplaceCustomReaderClasses() throws Exception {
        // -----------------------------------------------------------------
        // 1. Build a first map of custom readers and apply it
        // -----------------------------------------------------------------
        Map<Class<?>, JsonReader.JsonClassReader> firstMap = new HashMap<>();
        firstMap.put(DummyA.class, STUB_READER);

        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.replaceCustomReaderClasses(firstMap);

        // the method should return the same builder for chaining
        assertSame("replaceCustomReaderClasses must return the same builder", builder, returned);

        // -----------------------------------------------------------------
        // 2. Verify that the internal map now equals the first map
        // -----------------------------------------------------------------
        Map<?, ?> internalMap = getCustomReaderClasses(builder);
        assertEquals("Internal map should contain exactly the first entry", firstMap, internalMap);

        // -----------------------------------------------------------------
        // 3. Build a second map (different content) and replace the previous one
        // -----------------------------------------------------------------
        Map<Class<?>, JsonReader.JsonClassReader> secondMap = Collections.singletonMap(DummyB.class, STUB_READER);
        builder.replaceCustomReaderClasses(secondMap);

        // -----------------------------------------------------------------
        // 4. Verify that the internal map now equals the second map and no longer
        //    contains the first entry
        // -----------------------------------------------------------------
        Map<?, ?> afterReplaceMap = getCustomReaderClasses(builder);
        assertEquals("Internal map should be replaced by the second map", secondMap, afterReplaceMap);
        assertFalse("First entry must have been removed after replacement",
                afterReplaceMap.containsKey(DummyA.class));
    }

    /**
     * Uses reflection to obtain the private {@code customReaderClasses} field from
     * {@link ReadOptionsBuilder}. The field name is based on the current
     * implementation of the library; if the name changes, this test will need
     * to be updated accordingly.
     */
    @SuppressWarnings("unchecked")
    private static Map<?, ?> getCustomReaderClasses(ReadOptionsBuilder builder) throws Exception {
        Field field = ReadOptionsBuilder.class.getDeclaredField("customReaderClasses");
        field.setAccessible(true);
        return (Map<?, ?>) field.get(builder);
    }
}
