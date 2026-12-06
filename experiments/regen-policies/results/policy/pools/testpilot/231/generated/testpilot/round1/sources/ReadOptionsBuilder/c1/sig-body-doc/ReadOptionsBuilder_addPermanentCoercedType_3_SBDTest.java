package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.HashMap;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentCoercedType_3_SBDTest {

    @Test
    public void testAddPermanentCoercedType() throws Exception {
        // --- Arrange ---------------------------------------------------------
        // Access the private static map that stores the permanent coercions.
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_COERCED_TYPES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Class<?>> baseCoercedTypes = (Map<Class<?>, Class<?>>) mapField.get(null);

        // Preserve the original content so we can restore it after the test.
        Map<Class<?>, Class<?>> originalCopy = new HashMap<>(baseCoercedTypes);
        try {
            // Ensure a clean state for the test.
            baseCoercedTypes.clear();

            Class<?> source = java.util.ArrayList.class;
            Class<?> destination = java.util.LinkedList.class;

            // --- Act -----------------------------------------------------------
            ReadOptionsBuilder.addPermanentCoercedType(source, destination);

            // --- Assert --------------------------------------------------------
            assertTrue("Map should contain the source class after addition",
                    baseCoercedTypes.containsKey(source));
            assertEquals("Destination class should be the one we added",
                    destination, baseCoercedTypes.get(source));

            // Adding a second mapping for a different source should not affect the first.
            Class<?> source2 = java.util.HashMap.class;
            Class<?> destination2 = java.util.TreeMap.class;
            ReadOptionsBuilder.addPermanentCoercedType(source2, destination2);

            assertEquals("First mapping must stay unchanged",
                    destination, baseCoercedTypes.get(source));
            assertEquals("Second mapping must be present",
                    destination2, baseCoercedTypes.get(source2));

            // Adding a mapping for an existing source should replace the value.
            Class<?> newDestination = java.util.Vector.class;
            ReadOptionsBuilder.addPermanentCoercedType(source, newDestination);
            assertEquals("Existing source should be updated to new destination",
                    newDestination, baseCoercedTypes.get(source));
        } finally {
            // --- Cleanup --------------------------------------------------------
            // Restore the original map content to avoid side‑effects for other tests.
            baseCoercedTypes.clear();
            baseCoercedTypes.putAll(originalCopy);
        }
    }
}
