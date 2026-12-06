package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentCoercedType_3_SBTest {

    @Test
    public void testAddPermanentCoercedType() throws Exception {
        // Choose source and destination classes for the test
        Class<?> source = Integer.class;
        Class<?> destination = String.class;

        // Access the private static BASE_COERCED_TYPES map via reflection
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_COERCED_TYPES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Class<?>> baseCoercedTypes = (Map<Class<?>, Class<?>>) mapField.get(null);

        // Ensure a clean state: remove any existing entry for the source class
        Class<?> previous = baseCoercedTypes.remove(source);
        try {
            // Verify that the map does not contain the mapping before the call
            assertFalse("Map should not contain the source class before adding", baseCoercedTypes.containsKey(source));

            // Call the method under test
            ReadOptionsBuilder.addPermanentCoercedType(source, destination);

            // Verify that the mapping has been added
            assertTrue("Map should contain the source class after adding", baseCoercedTypes.containsKey(source));
            assertEquals("Destination class should be correctly stored", destination, baseCoercedTypes.get(source));
        } finally {
            // Clean up: restore previous state to avoid side‑effects for other tests
            if (previous != null) {
                baseCoercedTypes.put(source, previous);
            } else {
                baseCoercedTypes.remove(source);
            }
        }
    }
}
