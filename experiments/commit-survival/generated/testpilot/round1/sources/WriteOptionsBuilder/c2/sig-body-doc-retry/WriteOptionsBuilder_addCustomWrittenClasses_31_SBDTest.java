package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addCustomWrittenClasses_31_SBDTest {

    @Test
    public void testAddCustomWrittenClasses() throws Exception {
        // Arrange – create two dummy writers
        JsonWriter.JsonClassWriter writer1 = Mockito.mock(JsonWriter.JsonClassWriter.class);
        JsonWriter.JsonClassWriter writer2 = Mockito.mock(JsonWriter.JsonClassWriter.class);

        Map<Class<?>, JsonWriter.JsonClassWriter> firstMap = Collections.singletonMap(String.class, writer1);
        Map<Class<?>, JsonWriter.JsonClassWriter> secondMap = new HashMap<>();
        secondMap.put(Integer.class, writer2);

        // Act – add the first map, then the second map
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addCustomWrittenClasses(firstMap);
        builder.addCustomWrittenClasses(secondMap);

        // Use reflection to obtain the internal WriteOptions instance
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object writeOptions = optionsField.get(builder);

        // Use reflection to obtain the customWrittenClasses map from WriteOptions
        Field customMapField = writeOptions.getClass().getDeclaredField("customWrittenClasses");
        customMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> customMap =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) customMapField.get(writeOptions);

        // Assert – both entries are present and correctly associated
        assertNotNull("customWrittenClasses map should not be null", customMap);
        // The map may contain default writers in addition to the ones we added,
        // so we only verify that our entries are present.
        assertTrue("Map should contain at least the two added entries", customMap.size() >= 2);
        assertTrue("Map should contain String.class key", customMap.containsKey(String.class));
        assertTrue("Map should contain Integer.class key", customMap.containsKey(Integer.class));
        assertSame("Writer for String.class should be the one added first", writer1, customMap.get(String.class));
        assertSame("Writer for Integer.class should be the one added second", writer2, customMap.get(Integer.class));
    }
}
