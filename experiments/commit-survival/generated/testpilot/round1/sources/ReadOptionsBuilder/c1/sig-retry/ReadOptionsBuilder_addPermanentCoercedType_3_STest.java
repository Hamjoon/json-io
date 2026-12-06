package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentCoercedType_3_STest {

    @Test
    public void testAddPermanentCoercedType() throws Exception {
        // Choose two distinct classes for the test
        Class<?> sourceClass = String.class;
        Class<?> destinationClass = Integer.class;

        // Create a fresh builder instance
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Access the private map that holds the permanent coerced types for this builder instance
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("permanentCoercedTypes");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Class<?>> coercedMap = (Map<Class<?>, Class<?>>) mapField.get(builder);

        // Ensure a clean state for the test key
        coercedMap.remove(sourceClass);
        assertFalse("Pre‑condition: map should not contain the source class", coercedMap.containsKey(sourceClass));

        // Invoke the method under test
        builder.addPermanentCoercedType(sourceClass, destinationClass);

        // Verify that the mapping was added correctly
        assertTrue("Map should contain the source class after addition", coercedMap.containsKey(sourceClass));
        assertEquals("Destination class should be correctly recorded", destinationClass, coercedMap.get(sourceClass));
    }
}
