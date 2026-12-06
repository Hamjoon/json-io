package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentCoercedType_3_SDTest {

    @Test
    public void testAddPermanentCoercedType() throws Exception {
        // Choose a source class that is not normally used as a collection
        Class<?> source = java.util.Collections.EmptyList.class;
        // Destination class we want the source to be coerced to
        Class<?> destination = java.util.ArrayList.class;

        // Access the private static map that holds permanent coercions
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("PERMANENT_COERCED_TYPES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Class<?>> permanentMap = (Map<Class<?>, Class<?>>) mapField.get(null);

        // Preserve any existing entry for the source class so we can restore it later
        Class<?> previous = permanentMap.remove(source);

        try {
            // Ensure the map does not already contain the mapping
            assertFalse("Map should not contain the source class before adding", permanentMap.containsKey(source));

            // Call the method under test
            ReadOptionsBuilder.addPermanentCoercedType(source, destination);

            // Verify that the mapping was added correctly
            assertTrue("Map should contain the source class after adding", permanentMap.containsKey(source));
            assertEquals("Destination class should be the one we supplied", destination, permanentMap.get(source));
        } finally {
            // Restore the original state of the map to avoid side‑effects for other tests
            if (previous != null) {
                permanentMap.put(source, previous);
            } else {
                permanentMap.remove(source);
            }
        }
    }
}
