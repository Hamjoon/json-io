package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader.ClassFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceClassFactories_18_SBDTest {

    @Test
    public void testReplaceClassFactories() throws Exception {
        // Arrange – create a builder and two distinct factory maps
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        ClassFactory stringFactory = Mockito.mock(ClassFactory.class);
        Map<Class<?>, ClassFactory> firstMap = new HashMap<>();
        firstMap.put(String.class, stringFactory);

        ClassFactory integerFactory = Mockito.mock(ClassFactory.class);
        Map<Class<?>, ClassFactory> secondMap = new HashMap<>();
        secondMap.put(Integer.class, integerFactory);

        // Act – apply the first map
        builder.replaceClassFactories(firstMap);

        // Use reflection to obtain the internal classFactoryMap
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field mapField = options.getClass().getDeclaredField("classFactoryMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, ClassFactory> internalMap = (Map<Class<?>, ClassFactory>) mapField.get(options);

        // Assert – the map contains the String entry and nothing else
        assertEquals("Map should contain exactly one entry after first replace", 1, internalMap.size());
        assertTrue("Map should contain String.class key", internalMap.containsKey(String.class));
        assertSame("Factory for String.class should be the one we supplied", stringFactory, internalMap.get(String.class));

        // Act – replace with the second map
        builder.replaceClassFactories(secondMap);

        // Re‑fetch the map (the same instance is reused, but we read it again for clarity)
        @SuppressWarnings("unchecked")
        Map<Class<?>, ClassFactory> internalMapAfterSecond = (Map<Class<?>, ClassFactory>) mapField.get(options);

        // Assert – the previous entry has been cleared and only the new one remains
        assertEquals("Map should contain exactly one entry after second replace", 1, internalMapAfterSecond.size());
        assertFalse("Map should no longer contain String.class key", internalMapAfterSecond.containsKey(String.class));
        assertTrue("Map should contain Integer.class key", internalMapAfterSecond.containsKey(Integer.class));
        assertSame("Factory for Integer.class should be the one we supplied", integerFactory, internalMapAfterSecond.get(Integer.class));
    }
}
