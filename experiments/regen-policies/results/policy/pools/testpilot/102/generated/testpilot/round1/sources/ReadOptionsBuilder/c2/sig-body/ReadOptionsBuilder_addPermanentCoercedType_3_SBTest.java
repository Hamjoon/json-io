package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentCoercedType_3_SBTest {

    @Test
    public void testAddPermanentCoercedType() throws Exception {
        // Obtain the private static map that stores the permanent coerced types
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_COERCED_TYPES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Class<?>> baseCoercedTypes = (Map<Class<?>, Class<?>>) mapField.get(null);

        // Choose test classes that are unlikely to be present in the map already
        Class<?> sourceClass = String.class;
        Class<?> firstDestClass = Integer.class;
        Class<?> secondDestClass = Long.class;

        // Ensure a clean state for the source class
        Class<?> previous = baseCoercedTypes.remove(sourceClass);
        int sizeBefore = baseCoercedTypes.size();

        // First addition – map should grow by one and contain the mapping
        ReadOptionsBuilder.addPermanentCoercedType(sourceClass, firstDestClass);
        assertEquals("Map should contain the newly added mapping", firstDestClass, baseCoercedTypes.get(sourceClass));
        assertEquals("Map size should have increased by one", sizeBefore + 1, baseCoercedTypes.size());

        // Second addition with the same source but a different destination – map size stays the same,
        // but the value should be replaced
        ReadOptionsBuilder.addPermanentCoercedType(sourceClass, secondDestClass);
        assertEquals("Map should contain the updated destination class", secondDestClass, baseCoercedTypes.get(sourceClass));
        assertEquals("Map size should remain unchanged after overwriting", sizeBefore + 1, baseCoercedTypes.size());

        // Clean up – restore original state to avoid side‑effects for other tests
        if (previous != null) {
            baseCoercedTypes.put(sourceClass, previous);
        } else {
            baseCoercedTypes.remove(sourceClass);
        }
    }
}
