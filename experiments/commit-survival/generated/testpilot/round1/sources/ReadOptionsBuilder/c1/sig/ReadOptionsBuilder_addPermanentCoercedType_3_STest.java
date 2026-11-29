package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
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

        // Access the private static map that holds the permanent coerced types
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("PERMANENT_COERCED_TYPES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Class<?>> coercedMap = (Map<Class<?>, Class<?>>) mapField.get(null);

        // Ensure a clean state for the test key
        coercedMap.remove(sourceClass);
        assertFalse("Pre‑condition: map should not contain the source class", coercedMap.containsKey(sourceClass));

        // Invoke the method under test
        ReadOptionsBuilder.addPermanentCoercedType(sourceClass, destinationClass);

        // Verify that the mapping was added correctly
        assertTrue("Map should contain the source class after addition", coercedMap.containsKey(sourceClass));
        assertEquals("Destination class should be correctly recorded", destinationClass, coercedMap.get(sourceClass));
    }
}
