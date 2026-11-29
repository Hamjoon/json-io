package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.ArrayList;
import java.util.LinkedList;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_coerceClass_46_SBTest {

    @Test
    public void testCoerceClass() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Use reflection to obtain the internal options object and its coercedTypes map
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field coercedMapField = options.getClass().getDeclaredField("coercedTypes");
        coercedMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Class<?>> coercedMap = (Map<Class<?>, Class<?>>) coercedMapField.get(options);

        // Verify the map starts empty
        assertTrue("Coerced map should be empty initially", coercedMap.isEmpty());

        // Act 1: coerce a known class name
        builder.coerceClass("java.util.ArrayList", LinkedList.class);

        // Assert 1: the map now contains the expected entry
        assertEquals("Coerced map should contain exactly one entry", 1, coercedMap.size());
        assertTrue("Map should contain key ArrayList.class", coercedMap.containsKey(ArrayList.class));
        assertEquals("ArrayList should be coerced to LinkedList", LinkedList.class, coercedMap.get(ArrayList.class));

        // Act 2: attempt to coerce a non‑existent class name
        builder.coerceClass("non.existent.FooBarBaz", String.class);

        // Assert 2: the map size should remain unchanged and no new entry added
        assertEquals("Coerced map size should remain unchanged after invalid class name", 1, coercedMap.size());
        assertFalse("Map should not contain the bogus class as a key", coercedMap.containsKey(String.class));
    }
}
