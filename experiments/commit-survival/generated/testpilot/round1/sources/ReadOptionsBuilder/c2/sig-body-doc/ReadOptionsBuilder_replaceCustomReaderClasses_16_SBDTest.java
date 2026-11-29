package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceCustomReaderClasses_16_SBDTest {

    @Test
    public void testReplaceCustomReaderClasses() throws Exception {
        // Arrange – two distinct custom readers
        JsonReader.JsonClassReader reader1 = Mockito.mock(JsonReader.JsonClassReader.class);
        JsonReader.JsonClassReader reader2 = Mockito.mock(JsonReader.JsonClassReader.class);

        Map<Class<?>, JsonReader.JsonClassReader> firstMap = new HashMap<>();
        firstMap.put(String.class, reader1);

        Map<Class<?>, JsonReader.JsonClassReader> secondMap = new HashMap<>();
        secondMap.put(Integer.class, reader2);

        // Act – apply the first map, then replace it with the second map
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.replaceCustomReaderClasses(firstMap);
        builder.replaceCustomReaderClasses(secondMap);
        ReadOptions options = builder.build();

        // Use reflection to obtain the internal customReaderClasses map
        Field customMapField = ReadOptions.class.getDeclaredField("customReaderClasses");
        customMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.JsonClassReader> actualMap =
                (Map<Class<?>, JsonReader.JsonClassReader>) customMapField.get(options);

        // Assert – the map contains only the entries from the second call
        assertEquals("Custom reader map should contain exactly one entry", 1, actualMap.size());
        assertTrue("Map should contain Integer.class as key", actualMap.containsKey(Integer.class));
        assertSame("The stored reader should be the second mock", reader2, actualMap.get(Integer.class));
        assertFalse("Map should no longer contain the first key (String.class)", actualMap.containsKey(String.class));
    }
}
