package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceCustomReaderClasses_17_SBDTest {

    @Test
    public void testReplaceCustomReaderClasses() throws Exception {
        // Arrange – create a builder and two mock readers
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        JsonReader.JsonClassReader mockReader1 = Mockito.mock(JsonReader.JsonClassReader.class);
        JsonReader.JsonClassReader mockReader2 = Mockito.mock(JsonReader.JsonClassReader.class);

        Map<Class<?>, JsonReader.JsonClassReader> firstMap = new HashMap<>();
        firstMap.put(String.class, mockReader1);

        Map<Class<?>, JsonReader.JsonClassReader> secondMap = new HashMap<>();
        secondMap.put(Integer.class, mockReader2);

        // Act – replace with the first map
        builder.replaceCustomReaderClasses(firstMap);

        // Use reflection to obtain the internal customReaderClasses map
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field customReadersField = options.getClass().getDeclaredField("customReaderClasses");
        customReadersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.JsonClassReader> internalMap =
                (Map<Class<?>, JsonReader.JsonClassReader>) customReadersField.get(options);

        // Assert – after first replace the map contains exactly the first entry
        assertEquals(1, internalMap.size());
        assertTrue(internalMap.containsKey(String.class));
        assertSame(mockReader1, internalMap.get(String.class));

        // Act – replace with the second map
        builder.replaceCustomReaderClasses(secondMap);

        // Assert – the internal map should have been cleared and now contain only the second entry
        assertEquals(1, internalMap.size());
        assertFalse(internalMap.containsKey(String.class));
        assertTrue(internalMap.containsKey(Integer.class));
        assertSame(mockReader2, internalMap.get(Integer.class));
    }
}
