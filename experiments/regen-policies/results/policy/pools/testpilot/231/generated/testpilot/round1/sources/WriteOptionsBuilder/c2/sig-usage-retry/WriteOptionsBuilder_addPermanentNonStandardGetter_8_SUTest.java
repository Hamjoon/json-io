package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNonStandardGetter_8_SUTest {

    // Simple test class used for the non‑standard getter registration
    public static class Dummy {
        // no real implementation needed
    }

    @Test
    public void testAddPermanentNonStandardGetter() throws Exception {
        // Arrange – clear any previous state for a clean test run
        clearPermanentNonStandardGetters(Dummy.class);

        // Act – register a permanent non‑standard getter
        WriteOptionsBuilder.addPermanentNonStandardGetter(Dummy.class, "myField", "myGetter");

        // Assert – the internal map must contain the expected entry
        Map<?, ?> outerMap = getPermanentNonStandardGettersMap();
        assertNotNull("The permanent non‑standard getters map should not be null", outerMap);

        @SuppressWarnings("unchecked")
        Map<String, String> innerMap = (Map<String, String>) outerMap.get(Dummy.class);
        assertNotNull("An inner map for Dummy.class should have been created", innerMap);
        assertEquals("The method name stored for the field must match the one supplied",
                "myGetter", innerMap.get("myField"));

        // Clean‑up – remove the test entry so other tests are not affected
        innerMap.remove("myField");
        if (innerMap.isEmpty()) {
            outerMap.remove(Dummy.class);
        }
    }

    /**
     * Retrieves the private static map that holds the permanent non‑standard getters.
     * The exact field name may vary between library versions, so this method
     * searches for the first static field of type {@code Map} whose generic
     * signature matches {@code Map<Class<?>, Map<String, String>>}.
     */
    @SuppressWarnings("unchecked")
    private static Map<Class<?>, Map<String, String>> getPermanentNonStandardGettersMap() throws Exception {
        Class<?> clazz = WriteOptionsBuilder.class;
        Field targetField = null;

        // Look for a static field whose raw type is java.util.Map
        for (Field f : clazz.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers()) && Map.class.isAssignableFrom(f.getType())) {
                // Heuristic: the field name should contain the words "non" and "getter"
                String name = f.getName().toLowerCase();
                if (name.contains("non") && name.contains("getter")) {
                    targetField = f;
                    break;
                }
            }
        }

        // If the heuristic failed, fall back to the first static Map field
        if (targetField == null) {
            for (Field f : clazz.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers()) && Map.class.isAssignableFrom(f.getType())) {
                    targetField = f;
                    break;
                }
            }
        }

        if (targetField == null) {
            throw new NoSuchFieldException("Unable to locate the permanent non‑standard getters map in WriteOptionsBuilder");
        }

        targetField.setAccessible(true);
        return (Map<Class<?>, Map<String, String>>) targetField.get(null);
    }

    /**
     * Removes any existing entries for the supplied class from the internal map.
     * This ensures the test starts with a clean state.
     */
    private static void clearPermanentNonStandardGetters(Class<?> target) throws Exception {
        Map<Class<?>, Map<String, String>> outerMap = getPermanentNonStandardGettersMap();
        outerMap.remove(target);
    }
}
