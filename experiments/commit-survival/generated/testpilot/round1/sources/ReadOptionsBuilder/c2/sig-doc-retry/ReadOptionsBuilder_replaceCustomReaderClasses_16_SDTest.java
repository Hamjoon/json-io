package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ReadOptionsBuilder_replaceCustomReaderClasses_16_SDTest {

    @Test
    public void testReplaceCustomReaderClasses() throws Exception {
        // Arrange – create a builder and two different custom‑reader maps
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        JsonReader.JsonClassReader stringReader = mock(JsonReader.JsonClassReader.class);
        JsonReader.JsonClassReader integerReader = mock(JsonReader.JsonClassReader.class);

        Map<Class<?>, JsonReader.JsonClassReader> firstMap = new HashMap<>();
        firstMap.put(String.class, stringReader);
        builder.replaceCustomReaderClasses(firstMap);   // first registration

        Map<Class<?>, JsonReader.JsonClassReader> secondMap = new HashMap<>();
        secondMap.put(Integer.class, integerReader);
        builder.replaceCustomReaderClasses(secondMap); // should replace the first map

        // Act – obtain the internal map via reflection.
        // The field name changed in newer versions of json‑io; try both possible names.
        Field field;
        try {
            field = ReadOptionsBuilder.class.getDeclaredField("customReaderClasses");
        } catch (NoSuchFieldException e) {
            // Fallback for the actual field name used in the current library version
            field = ReadOptionsBuilder.class.getDeclaredField("customReaderClassMap");
        }
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.JsonClassReader> internalMap =
                (Map<Class<?>, JsonReader.JsonClassReader>) field.get(builder);

        // Assert – only the second map's entry should be present
        assertNotNull("Internal customReaderClasses map must not be null", internalMap);
        assertEquals("Map should contain exactly one entry after replacement", 1, internalMap.size());
        assertTrue("Map should contain Integer.class as key", internalMap.containsKey(Integer.class));
        assertFalse("Map should not contain String.class after replacement", internalMap.containsKey(String.class));
        assertSame("The stored reader for Integer.class must be the one we supplied",
                integerReader, internalMap.get(Integer.class));
    }
}
