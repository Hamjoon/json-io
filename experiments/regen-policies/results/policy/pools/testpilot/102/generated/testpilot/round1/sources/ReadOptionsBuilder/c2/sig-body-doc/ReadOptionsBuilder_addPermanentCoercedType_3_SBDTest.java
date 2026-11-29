package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentCoercedType_3_SBDTest {

    @Test
    public void testAddPermanentCoercedType() throws Exception {
        // The source and destination classes for the coercion test
        Class<?> source = java.util.ArrayList.class;
        Class<?> destination = java.util.LinkedList.class;

        // Access the private static BASE_COERCED_TYPES map via reflection
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_COERCED_TYPES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Class<?>> baseCoercedTypes = (Map<Class<?>, Class<?>>) mapField.get(null);

        // Ensure a clean state: remove any existing entry for the source class
        Class<?> previous = baseCoercedTypes.remove(source);
        try {
            // Verify that the map does not contain the mapping before the call
            assertNull("Pre‑condition failed: map already contains source class", baseCoercedTypes.get(source));

            // Call the method under test
            ReadOptionsBuilder.addPermanentCoercedType(source, destination);

            // Verify that the mapping was added
            Class<?> mapped = baseCoercedTypes.get(source);
            assertNotNull("Mapping should have been added", mapped);
            assertEquals("Destination class should match the one supplied", destination, mapped);
        } finally {
            // Restore original state to avoid side‑effects for other tests
            if (previous != null) {
                baseCoercedTypes.put(source, previous);
            } else {
                baseCoercedTypes.remove(source);
            }
        }
    }
}
