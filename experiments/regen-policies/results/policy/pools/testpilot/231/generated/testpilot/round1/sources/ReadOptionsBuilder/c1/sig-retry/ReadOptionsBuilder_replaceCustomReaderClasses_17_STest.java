package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Field;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ReadOptionsBuilder#replaceCustomReaderClasses(Map)}.
 */
public class ReadOptionsBuilder_replaceCustomReaderClasses_17_STest {

    // Dummy classes used as keys in the custom‑reader map
    private static class DummyA {}
    private static class DummyB {}

    @Test
    public void testReplaceCustomReaderClasses() throws Exception {
        // --------------------------------------------------------------------
        // 1. Build a first map with a single custom reader and apply it
        // --------------------------------------------------------------------
        JsonReader.JsonClassReader readerA = Mockito.mock(JsonReader.JsonClassReader.class);
        Map<Class<?>, JsonReader.JsonClassReader> firstMap = new HashMap<>();
        firstMap.put(DummyA.class, readerA);

        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.replaceCustomReaderClasses(firstMap);

        // Verify that the internal map now contains exactly the entry we added
        Map<?, ?> internalMap = getCustomReaderMap(builder);
        assertEquals("Builder should contain exactly one entry after first replace", 1, internalMap.size());
        assertTrue("Builder should contain DummyA as key", internalMap.containsKey(DummyA.class));
        assertSame("Builder should store the exact reader instance for DummyA", readerA, internalMap.get(DummyA.class));

        // --------------------------------------------------------------------
        // 2. Build a second map with a different custom reader and replace again
        // --------------------------------------------------------------------
        JsonReader.JsonClassReader readerB = Mockito.mock(JsonReader.JsonClassReader.class);
        Map<Class<?>, JsonReader.JsonClassReader> secondMap = new HashMap<>();
        secondMap.put(DummyB.class, readerB);

        builder.replaceCustomReaderClasses(secondMap);

        // Verify that the internal map now reflects only the second map
        internalMap = getCustomReaderMap(builder);
        assertEquals("Builder should contain exactly one entry after second replace", 1, internalMap.size());
        assertFalse("Builder should no longer contain DummyA after replacement", internalMap.containsKey(DummyA.class));
        assertTrue("Builder should contain DummyB as key after replacement", internalMap.containsKey(DummyB.class));
        assertSame("Builder should store the exact reader instance for DummyB", readerB, internalMap.get(DummyB.class));
    }

    /**
     * Retrieves the map of custom reader classes from a {@link ReadOptionsBuilder}
     * instance.  The map is stored inside the immutable {@link ReadOptions}
     * object produced by {@code builder.build()}.  This method first tries to
     * call a public {@code getCustomReaderClasses()} accessor; if that method
     * does not exist it falls back to reflection on the private field.
     *
     * @param builder the builder under test
     * @return the internal map of custom reader classes
     * @throws Exception if reflection fails
     */
    @SuppressWarnings("unchecked")
    private static Map<?, ?> getCustomReaderMap(ReadOptionsBuilder builder) throws Exception {
        // Build the immutable options object
        ReadOptions options = builder.build();

        // Prefer a public getter if it exists
        try {
            java.lang.reflect.Method getter = options.getClass()
                    .getMethod("getCustomReaderClasses");
            return (Map<?, ?>) getter.invoke(options);
        } catch (NoSuchMethodException ignored) {
            // No public getter – fall back to field access
        }

        // Access the private field directly
        Field field = options.getClass().getDeclaredField("customReaderClasses");
        field.setAccessible(true);
        return (Map<?, ?>) field.get(options);
    }
}
