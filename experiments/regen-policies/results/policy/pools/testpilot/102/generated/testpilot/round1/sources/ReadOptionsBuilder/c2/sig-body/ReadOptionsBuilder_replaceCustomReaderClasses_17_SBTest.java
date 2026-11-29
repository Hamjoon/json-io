package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceCustomReaderClasses_17_SBTest {

    @Test
    public void testReplaceCustomReaderClasses() throws Exception {
        // Arrange – create a builder and populate it with an initial custom‑reader map
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        Map<Class<?>, JsonReader.JsonClassReader> initialMap = new HashMap<>();
        JsonReader.JsonClassReader initialReader = Mockito.mock(JsonReader.JsonClassReader.class);
        initialMap.put(String.class, initialReader);

        // first replacement – establishes a known state
        builder.replaceCustomReaderClasses(initialMap);

        // Act – replace with a new map
        Map<Class<?>, JsonReader.JsonClassReader> newMap = new HashMap<>();
        JsonReader.JsonClassReader newReader = Mockito.mock(JsonReader.JsonClassReader.class);
        newMap.put(Integer.class, newReader);

        builder.replaceCustomReaderClasses(newMap);

        // Assert – the internal customReaderClasses map should contain ONLY the new entry
        // Use reflection to reach the private 'options' field and then its 'customReaderClasses' map
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field customMapField = options.getClass().getDeclaredField("customReaderClasses");
        customMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.JsonClassReader> actualMap =
                (Map<Class<?>, JsonReader.JsonClassReader>) customMapField.get(options);

        assertEquals("customReaderClasses should contain exactly one entry after replace", 1, actualMap.size());
        assertTrue("customReaderClasses should contain the Integer key", actualMap.containsKey(Integer.class));
        assertSame("The stored reader should be the one supplied in the new map", newReader, actualMap.get(Integer.class));
        assertFalse("The previous String key should have been cleared", actualMap.containsKey(String.class));
    }
}
