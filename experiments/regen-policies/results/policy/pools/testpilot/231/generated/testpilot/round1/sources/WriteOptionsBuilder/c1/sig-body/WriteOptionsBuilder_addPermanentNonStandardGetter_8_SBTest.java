package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNonStandardGetter_8_SBTest {

    // Simple dummy class used only for testing
    private static class Dummy {}

    @Test
    public void testAddPermanentNonStandardGetter() throws Exception {
        // Ensure a clean state before the test runs
        clearBaseMapFor(Dummy.class);

        // Act: register a non‑standard getter
        WriteOptionsBuilder.addPermanentNonStandardGetter(Dummy.class, "myField", "myGetter");

        // Use reflection to obtain the private static BASE_NONSTANDARD_GETTERS map
        Field baseField = WriteOptionsBuilder.class.getDeclaredField("BASE_NONSTANDARD_GETTERS");
        baseField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMap<Class<?>, Map<String, String>> baseMap =
                (ConcurrentHashMap<Class<?>, Map<String, String>>) baseField.get(null);

        // Verify that the outer map now contains an entry for Dummy.class
        assertTrue("BASE_NONSTANDARD_GETTERS should contain Dummy.class", baseMap.containsKey(Dummy.class));

        // Verify the inner map contains the expected field‑to‑method mapping
        Map<String, String> innerMap = baseMap.get(Dummy.class);
        assertNotNull("Inner map for Dummy.class should not be null", innerMap);
        assertEquals("Inner map should contain exactly one entry", 1, innerMap.size());
        assertEquals("myGetter", innerMap.get("myField"));

        // Clean up after ourselves so other tests are not affected
        clearBaseMapFor(Dummy.class);
    }

    /**
     * Removes any entry for the supplied class from the private BASE_NONSTANDARD_GETTERS map.
     */
    private void clearBaseMapFor(Class<?> clazz) throws Exception {
        Field baseField = WriteOptionsBuilder.class.getDeclaredField("BASE_NONSTANDARD_GETTERS");
        baseField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMap<Class<?>, Map<String, String>> baseMap =
                (ConcurrentHashMap<Class<?>, Map<String, String>>) baseField.get(null);
        baseMap.remove(clazz);
    }
}
