package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceCustomReaderClasses_17_SDTest {

    @Test
    public void testReplaceCustomReaderClasses() throws Exception {
        // Arrange – first map with a dummy reader
        JsonReader.JsonClassReader dummyReader1 = new JsonReader.JsonClassReader() {
            // JsonClassReader is a marker interface in the current library version,
            // so no methods need to be implemented.
        };
        Map<Class<?>, JsonReader.JsonClassReader> firstMap = new HashMap<>();
        firstMap.put(String.class, dummyReader1);

        // Arrange – second map with a different dummy reader
        JsonReader.JsonClassReader dummyReader2 = new JsonReader.JsonClassReader() {
            // Another dummy implementation.
        };
        Map<Class<?>, JsonReader.JsonClassReader> secondMap = new HashMap<>();
        secondMap.put(Integer.class, dummyReader2);

        // Act – set the first map, then replace with the second map
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .replaceCustomReaderClasses(firstMap)
                .replaceCustomReaderClasses(secondMap);

        // Use reflection to obtain the internal map that the builder holds
        Field field = ReadOptionsBuilder.class.getDeclaredField("customReaderClasses");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.JsonClassReader> internalMap =
                (Map<Class<?>, JsonReader.JsonClassReader>) field.get(builder);

        // Assert – the internal map should contain only the entries from the second map
        assertEquals("Custom reader map should contain exactly one entry after replacement",
                1, internalMap.size());
        assertTrue("Custom reader map should contain Integer.class key",
                internalMap.containsKey(Integer.class));
        assertSame("Custom reader for Integer.class should be the second dummy reader",
                dummyReader2, internalMap.get(Integer.class));

        // Also verify that the first entry (String.class) is no longer present
        assertFalse("Custom reader map should not contain String.class after replacement",
                internalMap.containsKey(String.class));
    }
}
