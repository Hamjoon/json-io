package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceCustomReaderClasses_17_SBTest {

    @Test
    public void testReplaceCustomReaderClasses() throws Exception {
        // Arrange – create a builder and give it an initial customReaderClasses map
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // dummy reader 1
        JsonReader.JsonClassReader dummyReader1 = new JsonReader.JsonClassReader() {
            @Override
            public Object read(JsonReader jsonReader, Map<String, Object> jsonObject, Class<?> type) {
                return null;
            }
        };
        Map<Class<?>, JsonReader.JsonClassReader> initialMap = new HashMap<>();
        initialMap.put(String.class, dummyReader1);

        // use reflection to inject the initial map into the builder's options
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        Field customMapField = options.getClass().getDeclaredField("customReaderClasses");
        customMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.JsonClassReader> internalMap =
                (Map<Class<?>, JsonReader.JsonClassReader>) customMapField.get(options);
        internalMap.putAll(initialMap); // simulate having a pre‑existing map

        // Act – replace with a new map containing different entries
        JsonReader.JsonClassReader dummyReader2 = new JsonReader.JsonClassReader() {
            @Override
            public Object read(JsonReader jsonReader, Map<String, Object> jsonObject, Class<?> type) {
                return null;
            }
        };
        JsonReader.JsonClassReader dummyReader3 = new JsonReader.JsonClassReader() {
            @Override
            public Object read(JsonReader jsonReader, Map<String, Object> jsonObject, Class<?> type) {
                return null;
            }
        };
        Map<Class<?>, JsonReader.JsonClassReader> newMap = new HashMap<>();
        newMap.put(Integer.class, dummyReader2);
        newMap.put(Long.class, dummyReader3);

        builder.replaceCustomReaderClasses(newMap);

        // Assert – the internal map should now contain exactly the new entries
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.JsonClassReader> afterReplace =
                (Map<Class<?>, JsonReader.JsonClassReader>) customMapField.get(options);

        assertEquals("Custom reader map should contain exactly the new entries",
                newMap.size(), afterReplace.size());
        assertTrue("Map should contain Integer.class key", afterReplace.containsKey(Integer.class));
        assertTrue("Map should contain Long.class key", afterReplace.containsKey(Long.class));
        assertSame("Reader for Integer.class should be the one supplied",
                dummyReader2, afterReplace.get(Integer.class));
        assertSame("Reader for Long.class should be the one supplied",
                dummyReader3, afterReplace.get(Long.class));
        assertFalse("Old key String.class should have been removed",
                afterReplace.containsKey(String.class));
    }
}
