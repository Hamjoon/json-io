package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_setCustomWrittenClasses_30_SBDTest {

    @Test
    public void testSetCustomWrittenClasses() throws Exception {
        // first custom writer map
        JsonWriter.JsonClassWriter writer1 = Mockito.mock(JsonWriter.JsonClassWriter.class);
        Map<Class<?>, JsonWriter.JsonClassWriter> firstMap = new HashMap<>();
        firstMap.put(String.class, writer1);

        // second custom writer map
        JsonWriter.JsonClassWriter writer2 = Mockito.mock(JsonWriter.JsonClassWriter.class);
        Map<Class<?>, JsonWriter.JsonClassWriter> secondMap = new HashMap<>();
        secondMap.put(Integer.class, writer2);

        // create builder and set first map
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.setCustomWrittenClasses(firstMap);

        // obtain the internal WriteOptions instance via reflection
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object writeOptions = optionsField.get(builder);

        // obtain the customWrittenClasses map from WriteOptions
        Field customMapField = writeOptions.getClass().getDeclaredField("customWrittenClasses");
        customMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> customMap = (Map<Class<?>, JsonWriter.JsonClassWriter>) customMapField.get(writeOptions);

        // verify that the first map was stored correctly
        assertEquals("Custom map should contain exactly one entry after first set", 1, customMap.size());
        assertTrue("Custom map should contain String.class key", customMap.containsKey(String.class));
        assertSame("Stored writer should be the one supplied for String.class", writer1, customMap.get(String.class));

        // now set the second map – this should clear the previous entries
        builder.setCustomWrittenClasses(secondMap);

        // re‑read the map (the same WriteOptions instance is reused)
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> customMapAfter = (Map<Class<?>, JsonWriter.JsonClassWriter>) customMapField.get(writeOptions);

        // verify that only the second entry remains
        assertEquals("Custom map should contain exactly one entry after second set", 1, customMapAfter.size());
        assertTrue("Custom map should contain Integer.class key", customMapAfter.containsKey(Integer.class));
        assertFalse("Custom map should no longer contain String.class key", customMapAfter.containsKey(String.class));
        assertSame("Stored writer should be the one supplied for Integer.class", writer2, customMapAfter.get(Integer.class));
    }
}
