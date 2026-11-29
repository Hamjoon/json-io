package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.factory.ConvertableFactory;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceClassFactories_18_SBTest {

    @Test
    public void testReplaceClassFactories() throws Exception {
        // Arrange – create a builder and populate it with an initial factory map
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        Map<Class<?>, JsonReader.ClassFactory> initialMap = new HashMap<>();
        // ConvertableFactory requires the target class as a constructor argument
        initialMap.put(String.class, new ConvertableFactory<>(String.class));
        builder.replaceClassFactories(initialMap);

        // Act – replace the map with a new one
        Map<Class<?>, JsonReader.ClassFactory> newMap = new HashMap<>();
        newMap.put(Integer.class, new ConvertableFactory<>(Integer.class));
        builder.replaceClassFactories(newMap);

        // Use reflection to obtain the internal ReadOptions instance and its classFactoryMap
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object readOptions = optionsField.get(builder);

        Field mapField = readOptions.getClass().getDeclaredField("classFactoryMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> actualMap =
                (Map<Class<?>, JsonReader.ClassFactory>) mapField.get(readOptions);

        // Assert – the map should contain only the entries from the last call
        assertEquals("classFactoryMap should contain exactly one entry after replacement",
                1, actualMap.size());
        assertTrue("classFactoryMap should contain Integer.class key",
                actualMap.containsKey(Integer.class));
        assertFalse("classFactoryMap should no longer contain String.class key",
                actualMap.containsKey(String.class));
        assertSame("The factory instance should be the one supplied in the new map",
                newMap.get(Integer.class), actualMap.get(Integer.class));
    }
}
