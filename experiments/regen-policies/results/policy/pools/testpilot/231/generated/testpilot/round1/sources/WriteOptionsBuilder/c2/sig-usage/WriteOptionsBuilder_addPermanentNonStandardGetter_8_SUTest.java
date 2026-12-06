package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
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
     * The field name in the library may be either {@code permanentNonStandardGetters}
     * or {@code PERMANENT_NON_STANDARD_GETTERS}; this method tries both.
     */
    @SuppressWarnings("unchecked")
    private static Map<Class<?>, Map<String, String>> getPermanentNonStandardGettersMap() throws Exception {
        Class<?> clazz = WriteOptionsBuilder.class;
        Field field;
        try {
            field = clazz.getDeclaredField("permanentNonStandardGetters");
        } catch (NoSuchFieldException e) {
            field = clazz.getDeclaredField("PERMANENT_NON_STANDARD_GETTERS");
        }
        field.setAccessible(true);
        return (Map<Class<?>, Map<String, String>>) field.get(null);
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
