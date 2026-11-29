package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNonStandardGetter_8_SBUTest {

    @Test
    public void testAddPermanentNonStandardGetter() throws Exception {
        // Choose a class that is unlikely to be used elsewhere in the test suite
        Class<?> testClass = java.time.Instant.class;
        String fieldName = "testField";
        String methodName = "testMethod";

        // Access the private static BASE_NONSTANDARD_GETTERS map via reflection
        Field baseField = WriteOptionsBuilder.class.getDeclaredField("BASE_NONSTANDARD_GETTERS");
        baseField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> baseMap = (Map<Class<?>, Map<String, String>>) baseField.get(null);

        // Ensure a clean state for the test class before we start
        baseMap.remove(testClass);

        // Verify that the map does not contain the test class yet
        assertFalse("Pre‑condition: map should not contain the test class", baseMap.containsKey(testClass));

        // Call the method under test
        WriteOptionsBuilder.addPermanentNonStandardGetter(testClass, fieldName, methodName);

        // Verify that the outer map now contains the test class
        assertTrue("BASE_NONSTANDARD_GETTERS should contain the test class after addition", baseMap.containsKey(testClass));

        // Verify the inner map contains the expected field‑to‑method mapping
        Map<String, String> innerMap = baseMap.get(testClass);
        assertNotNull("Inner map for the test class should not be null", innerMap);
        assertEquals("Inner map should contain exactly one entry", 1, innerMap.size());
        assertEquals("Method name should be stored correctly", methodName, innerMap.get(fieldName));

        // Add a second field for the same class to ensure the inner map is updated, not replaced
        String secondField = "secondField";
        String secondMethod = "secondMethod";
        WriteOptionsBuilder.addPermanentNonStandardGetter(testClass, secondField, secondMethod);

        // Re‑fetch the inner map and verify both entries are present
        innerMap = baseMap.get(testClass);
        assertEquals("Inner map should now contain two entries", 2, innerMap.size());
        assertEquals("First method name should remain unchanged", methodName, innerMap.get(fieldName));
        assertEquals("Second method name should be stored correctly", secondMethod, innerMap.get(secondField));

        // Clean up: remove the test class entry to avoid side‑effects on other tests
        baseMap.remove(testClass);
        assertFalse("Cleanup: map should no longer contain the test class", baseMap.containsKey(testClass));
    }
}
