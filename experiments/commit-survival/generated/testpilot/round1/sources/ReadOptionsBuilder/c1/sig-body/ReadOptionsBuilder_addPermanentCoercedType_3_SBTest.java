package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentCoercedType_3_SBTest {

    @Test
    public void testAddPermanentCoercedType() throws Exception {
        // Obtain the private static map that holds the permanent coerced types
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_COERCED_TYPES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Class<?>> coercedMap = (Map<Class<?>, Class<?>>) mapField.get(null);

        // Preserve any existing mapping for the test key so we can restore it later
        Class<?> testSource = String.class;
        Class<?> testDestination = Integer.class;
        Class<?> originalDestination = coercedMap.get(testSource);

        try {
            // Ensure the map does not already contain the test mapping
            coercedMap.remove(testSource);

            // Call the method under test
            ReadOptionsBuilder.addPermanentCoercedType(testSource, testDestination);

            // Verify that the mapping was added correctly
            assertTrue("The map should contain the source class after addition", coercedMap.containsKey(testSource));
            assertEquals("The destination class should be the one that was added",
                    testDestination, coercedMap.get(testSource));
        } finally {
            // Restore original state to avoid side‑effects for other tests
            if (originalDestination != null) {
                coercedMap.put(testSource, originalDestination);
            } else {
                coercedMap.remove(testSource);
            }
        }
    }
}
