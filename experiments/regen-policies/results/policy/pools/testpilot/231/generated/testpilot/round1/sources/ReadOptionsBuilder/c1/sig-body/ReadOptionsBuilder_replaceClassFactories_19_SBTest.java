package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceClassFactories_19_SBTest {

    @Test
    public void testReplaceClassFactories() throws Exception {
        // first map – will be overwritten
        Map<Class<?>, JsonReader.ClassFactory> first = new HashMap<>();
        first.put(String.class, Mockito.mock(JsonReader.ClassFactory.class));

        // second map – the one that should finally be present
        Map<Class<?>, JsonReader.ClassFactory> second = new HashMap<>();
        second.put(Integer.class, Mockito.mock(JsonReader.ClassFactory.class));
        second.put(Long.class, Mockito.mock(JsonReader.ClassFactory.class));

        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // populate with the first map
        builder.replaceClassFactories(first);

        // now replace with the second map
        builder.replaceClassFactories(second);

        // ---- use reflection to inspect the internal map ----
        // 1. obtain the private 'options' field of the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // 2. obtain the private 'classFactoryMap' field of the options object
        Field mapField = options.getClass().getDeclaredField("classFactoryMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> actualMap =
                (Map<Class<?>, JsonReader.ClassFactory>) mapField.get(options);

        // ---- assertions ----
        // the map should contain exactly the entries from the second map
        assertEquals("Map size should match the second map", second.size(), actualMap.size());
        assertTrue("Map should contain Integer key", actualMap.containsKey(Integer.class));
        assertTrue("Map should contain Long key", actualMap.containsKey(Long.class));
        assertSame("Factory for Integer should be the same instance",
                second.get(Integer.class), actualMap.get(Integer.class));
        assertSame("Factory for Long should be the same instance",
                second.get(Long.class), actualMap.get(Long.class));

        // ensure the entry from the first map has been removed
        assertFalse("Map should not contain String key after replacement",
                actualMap.containsKey(String.class));
    }
}
