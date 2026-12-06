package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentAlias_2_STest {

    // Simple dummy class used for alias registration
    private static class Dummy {}

    @Test
    public void testAddPermanentAlias() throws Exception {
        // Ensure a clean state: remove any existing entry for Dummy (in case other tests ran)
        clearExistingAlias(Dummy.class);

        // Register a permanent alias for Dummy
        WriteOptionsBuilder.addPermanentAlias(Dummy.class, "DummyAlias");

        // Locate the static Map that holds permanent aliases inside WriteOptionsBuilder
        Field aliasMapField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                // Heuristic: the field should be static and hold Class‑>String entries
                if ((f.getModifiers() & java.lang.reflect.Modifier.STATIC) != 0) {
                    aliasMapField = f;
                    break;
                }
            }
        }
        assertNotNull("Could not locate the permanent alias map inside WriteOptionsBuilder", aliasMapField);
        aliasMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, String> aliasMap = (Map<Class<?>, String>) aliasMapField.get(null);

        // Verify that the alias was stored correctly
        assertTrue("Alias map should contain the Dummy class after registration", aliasMap.containsKey(Dummy.class));
        assertEquals("Alias value for Dummy class is incorrect", "DummyAlias", aliasMap.get(Dummy.class));

        // Clean up: remove the test entry so it does not affect other tests
        aliasMap.remove(Dummy.class);
    }

    /**
     * Helper that removes a previously registered alias for the given class, if present.
     */
    private void clearExistingAlias(Class<?> clazz) throws Exception {
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                if ((f.getModifiers() & java.lang.reflect.Modifier.STATIC) != 0) {
                    f.setAccessible(true);
                    @SuppressWarnings("unchecked")
                    Map<Class<?>, String> map = (Map<Class<?>, String>) f.get(null);
                    map.remove(clazz);
                    break;
                }
            }
        }
    }
}
