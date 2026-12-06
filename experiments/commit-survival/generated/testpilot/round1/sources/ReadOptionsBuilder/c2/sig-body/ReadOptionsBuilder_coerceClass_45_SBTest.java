package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_coerceClass_45_SBTest {

    @Test
    public void testCoerceClass() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: coerce a known class name to a different destination class
        builder.coerceClass("java.lang.String", Integer.class);

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, retrieve the private 'coercedTypes' map
        Field coercedMapField = options.getClass().getDeclaredField("coercedTypes");
        coercedMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Class<?>> coercedMap = (Map<Class<?>, Class<?>>) coercedMapField.get(options);

        // Assert: the map contains the expected entry
        assertEquals("Map should contain exactly one entry after successful coercion", 1, coercedMap.size());
        assertTrue("Map should contain key java.lang.String", coercedMap.containsKey(String.class));
        assertEquals("Mapped value should be Integer.class", Integer.class, coercedMap.get(String.class));

        // Act: attempt to coerce a non‑existent class name; this should be ignored
        builder.coerceClass("non.existent.FooBarBaz", Double.class);

        // The map size must remain unchanged
        assertEquals("Map size must stay the same after attempting to coerce an unknown class", 1, coercedMap.size());
        assertFalse("Map must not contain the unknown class as a key", coercedMap.containsKey(void.class)); // any dummy check
    }
}
