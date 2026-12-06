package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNonStandardGetter_8_SBTest {

    // Simple class used only for the test
    private static class Sample { }

    /**
     * Clears any entry for the given class from the internal BASE_NONSTANDARD_GETTERS map.
     * This keeps the test isolated and prevents side‑effects for other tests.
     */
    private void clearEntry(Class<?> clazz) throws Exception {
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_NONSTANDARD_GETTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMap<Class<?>, Map<String, String>> baseMap =
                (ConcurrentHashMap<Class<?>, Map<String, String>>) mapField.get(null);
        if (baseMap != null) {
            baseMap.remove(clazz);
        }
    }

    @Test
    public void testAddPermanentNonStandardGetter() throws Exception {
        Class<?> testClass = Sample.class;
        String fieldName = "customField";
        String methodName = "customGetter";

        // Ensure a clean state before invoking the method under test
        clearEntry(testClass);

        // Call the static method we are testing
        WriteOptionsBuilder.addPermanentNonStandardGetter(testClass, fieldName, methodName);

        // Retrieve the private static map that stores the non‑standard getters
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_NONSTANDARD_GETTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMap<Class<?>, Map<String, String>> baseMap =
                (ConcurrentHashMap<Class<?>, Map<String, String>>) mapField.get(null);

        // Verify that the outer map now contains an entry for our test class
        assertTrue("BASE_NONSTANDARD_GETTERS should contain the test class", baseMap.containsKey(testClass));

        // Verify that the inner map contains the expected field‑to‑method mapping
        Map<String, String> innerMap = baseMap.get(testClass);
        assertNotNull("Inner map for the test class should not be null", innerMap);
        assertEquals("Method name should be stored for the given field", methodName, innerMap.get(fieldName));
    }
}
