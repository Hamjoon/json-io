package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceCustomReaderClasses_16_SDTest {

    @Test
    public void testReplaceCustomReaderClasses() throws Exception {
        // Arrange – create a builder and two distinct custom‑reader maps
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        JsonReader.JsonClassReader stringReader = new JsonReader.JsonClassReader() {
            @Override
            public Object read(JsonReader json, Class<?> type, ReadOptions options) {
                return "mockString";
            }
        };

        JsonReader.JsonClassReader integerReader = new JsonReader.JsonClassReader() {
            @Override
            public Object read(JsonReader json, Class<?> type, ReadOptions options) {
                return 42;
            }
        };

        Map<Class<?>, JsonReader.JsonClassReader> firstMap = new HashMap<>();
        firstMap.put(String.class, stringReader);

        Map<Class<?>, JsonReader.JsonClassReader> secondMap = new HashMap<>();
        secondMap.put(Integer.class, integerReader);

        // Act – first replacement
        builder.replaceCustomReaderClasses(firstMap);

        // Assert – internal map contains only the first entry
        Map<?, ?> internalMap = getCustomReaderClasses(builder);
        assertEquals("Internal map should contain exactly one entry after first replace", 1, internalMap.size());
        assertTrue("String.class should be present after first replace", internalMap.containsKey(String.class));
        assertSame("The stored reader for String.class should be the one we supplied", stringReader, internalMap.get(String.class));

        // Act – second replacement (should overwrite the previous map)
        builder.replaceCustomReaderClasses(secondMap);

        // Assert – internal map now contains only the second entry
        internalMap = getCustomReaderClasses(builder);
        assertEquals("Internal map should contain exactly one entry after second replace", 1, internalMap.size());
        assertTrue("Integer.class should be present after second replace", internalMap.containsKey(Integer.class));
        assertSame("The stored reader for Integer.class should be the one we supplied", integerReader, internalMap.get(Integer.class));
        assertFalse("String.class should no longer be present after second replace", internalMap.containsKey(String.class));
    }

    /**
     * Uses reflection to obtain the private {@code customReaderClasses} field from {@link ReadOptionsBuilder}.
     *
     * @param builder the builder instance under test
     * @return the map stored inside the builder (may be null if the builder has not been configured)
     * @throws Exception if reflection fails
     */
    @SuppressWarnings("unchecked")
    private static Map<?, ?> getCustomReaderClasses(ReadOptionsBuilder builder) throws Exception {
        Field field = ReadOptionsBuilder.class.getDeclaredField("customReaderClasses");
        field.setAccessible(true);
        return (Map<?, ?>) field.get(builder);
    }
}
