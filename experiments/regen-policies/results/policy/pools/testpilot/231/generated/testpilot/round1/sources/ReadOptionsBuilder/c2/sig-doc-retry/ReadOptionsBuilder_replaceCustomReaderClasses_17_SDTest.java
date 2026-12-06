package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceCustomReaderClasses_17_SDTest {

    @Test
    public void testReplaceCustomReaderClasses() throws Exception {
        // Arrange – first map with a custom reader for String
        JsonReader.JsonClassReader stringReader = Mockito.mock(JsonReader.JsonClassReader.class);
        Map<Class<?>, JsonReader.JsonClassReader> firstMap = Collections.singletonMap(String.class, stringReader);

        // Arrange – second map with a custom reader for Integer
        JsonReader.JsonClassReader integerReader = Mockito.mock(JsonReader.JsonClassReader.class);
        Map<Class<?>, JsonReader.JsonClassReader> secondMap = Collections.singletonMap(Integer.class, integerReader);

        // Act – create builder and replace custom readers twice
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.replaceCustomReaderClasses(firstMap);   // first replacement
        builder.replaceCustomReaderClasses(secondMap); // second replacement should overwrite

        // Use reflection to obtain the private map that stores the custom readers.
        // The exact field name may vary between library versions, so locate it by type.
        Field mapField = null;
        for (Field f : ReadOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                mapField = f;
                break;
            }
        }
        assertNotNull("Could not locate the internal Map field in ReadOptionsBuilder", mapField);
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.JsonClassReader> internalMap =
                (Map<Class<?>, JsonReader.JsonClassReader>) mapField.get(builder);

        // Assert – only the second map's entry is present
        assertNotNull("Internal customReaderClasses map should not be null", internalMap);
        assertEquals("Map should contain exactly one entry after second replacement", 1, internalMap.size());
        assertTrue("Map should contain Integer.class as key", internalMap.containsKey(Integer.class));
        assertFalse("Map should no longer contain String.class as key", internalMap.containsKey(String.class));
        assertSame("The stored reader should be the one supplied in the second map",
                integerReader, internalMap.get(Integer.class));
    }
}
