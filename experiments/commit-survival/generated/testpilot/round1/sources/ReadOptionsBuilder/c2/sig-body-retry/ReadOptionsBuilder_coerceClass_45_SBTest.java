package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_coerceClass_45_SBTest {

    @Test
    public void testCoerceClass() throws Exception {
        // Arrange: create a fresh builder and obtain the internal coercedTypes map
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Reach the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, retrieve the private 'coercedTypes' map
        Field coercedMapField = options.getClass().getDeclaredField("coercedTypes");
        coercedMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Class<?>> coercedMap = (Map<Class<?>, Class<?>>) coercedMapField.get(options);

        // Record the initial size of the map (the builder may ship with default coercions)
        int initialSize = coercedMap.size();

        // Act: coerce a known class name to a different destination class
        builder.coerceClass("java.lang.String", Integer.class);

        // Assert: the map now contains the expected entry and its size grew by exactly one
        assertEquals("Map size should increase by one after a new coercion",
                initialSize + 1, coercedMap.size());
        assertTrue("Map should contain key java.lang.String", coercedMap.containsKey(String.class));
        assertEquals("Mapped value should be Integer.class", Integer.class, coercedMap.get(String.class));

        // Act: attempt to coerce a non‑existent class name; this should be ignored
        builder.coerceClass("non.existent.FooBarBaz", Double.class);

        // The map size must remain unchanged after the failed coercion
        assertEquals("Map size must stay the same after attempting to coerce an unknown class",
                initialSize + 1, coercedMap.size());
        // Ensure the unknown class was not added (any dummy check that cannot be true)
        assertFalse("Map must not contain a dummy key (void.class) after failed coercion",
                coercedMap.containsKey(void.class));
    }
}
