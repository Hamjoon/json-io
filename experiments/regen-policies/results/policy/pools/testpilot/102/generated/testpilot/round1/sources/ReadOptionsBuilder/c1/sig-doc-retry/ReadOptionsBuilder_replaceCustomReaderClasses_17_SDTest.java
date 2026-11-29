package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceCustomReaderClasses_17_SDTest {

    @Test
    public void testReplaceCustomReaderClasses() throws Exception {
        // Arrange – create a builder and two mock readers
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        JsonReader.JsonClassReader reader1 = Mockito.mock(JsonReader.JsonClassReader.class);
        JsonReader.JsonClassReader reader2 = Mockito.mock(JsonReader.JsonClassReader.class);

        Map<Class<?>, JsonReader.JsonClassReader> firstMap = new HashMap<>();
        firstMap.put(String.class, reader1);

        Map<Class<?>, JsonReader.JsonClassReader> secondMap = new HashMap<>();
        secondMap.put(Integer.class, reader2);

        // Act – first replacement
        builder.replaceCustomReaderClasses(firstMap);

        // Assert – internal map contains only the first entry
        Map<?, ?> internalMap = getCustomReaderClasses(builder);
        assertEquals("Map should contain exactly one entry after first replace", 1, internalMap.size());
        assertTrue("Map should contain String.class key", internalMap.containsKey(String.class));
        assertSame("Map should contain the first mock reader", reader1, internalMap.get(String.class));

        // Act – second replacement (should overwrite previous map)
        builder.replaceCustomReaderClasses(secondMap);

        // Assert – internal map now contains only the second entry
        internalMap = getCustomReaderClasses(builder);
        assertEquals("Map should contain exactly one entry after second replace", 1, internalMap.size());
        assertFalse("Map should no longer contain String.class key", internalMap.containsKey(String.class));
        assertTrue("Map should contain Integer.class key", internalMap.containsKey(Integer.class));
        assertSame("Map should contain the second mock reader", reader2, internalMap.get(Integer.class));
    }

    /**
     * Uses reflection to obtain the private field that stores the custom reader classes map.
     * The map lives inside the {@link ReadOptions} instance produced by the builder.
     *
     * @param builder the {@link ReadOptionsBuilder} instance under test
     * @return the map stored inside the built {@link ReadOptions}
     * @throws Exception if reflection fails
     */
    @SuppressWarnings("unchecked")
    private Map<?, ?> getCustomReaderClasses(ReadOptionsBuilder builder) throws Exception {
        // Build the ReadOptions object – this is where the map is actually stored.
        ReadOptions options = builder.build();

        // The field name in ReadOptions is "customReaderClasses".
        Field field = ReadOptions.class.getDeclaredField("customReaderClasses");
        field.setAccessible(true);
        return (Map<?, ?>) field.get(options);
    }
}
