package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.time.Instant;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNonStandardGetter_7_SBUTest {

    @Test
    public void testAddPermanentNonStandardGetter() throws Exception {
        // Arrange – pick a class and a unique field/method pair
        Class<?> clazz = Instant.class;
        String fieldName = "testField";
        String methodName = "getEpochSecond";

        // Access the private static map that stores the permanent non‑standard getters
        java.lang.reflect.Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_NONSTANDARD_GETTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> baseMap = (Map<Class<?>, Map<String, String>>) mapField.get(null);

        // Ensure a clean state for this class (remove any previous entries that might interfere)
        baseMap.remove(clazz);
        assertFalse("Pre‑condition failed: map should not contain the test class", baseMap.containsKey(clazz));

        // Act – add the permanent non‑standard getter
        WriteOptionsBuilder.addPermanentNonStandardGetter(clazz, fieldName, methodName);

        // Assert – the outer map now contains an entry for the class
        assertTrue("Outer map should contain the test class after addition", baseMap.containsKey(clazz));

        // Assert – the inner map contains the correct field‑to‑method mapping
        Map<String, String> innerMap = baseMap.get(clazz);
        assertNotNull("Inner map for the test class should not be null", innerMap);
        assertEquals("Method name should be stored correctly for the field", methodName, innerMap.get(fieldName));

        // Clean‑up – remove the test entry so other tests are not affected
        baseMap.remove(clazz);
    }
}
