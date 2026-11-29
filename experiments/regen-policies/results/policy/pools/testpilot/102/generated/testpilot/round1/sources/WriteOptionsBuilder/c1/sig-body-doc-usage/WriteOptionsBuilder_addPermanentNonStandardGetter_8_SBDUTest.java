package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNonStandardGetter_8_SBDUTest {

    @Test
    public void testAddPermanentNonStandardGetter() throws Exception {
        // Arrange – pick a class and a fake property/method pair
        Class<?> testClass = String.class;
        String testField = "myField";
        String testMethod = "myMethod";

        // Obtain the private static BASE_NONSTANDARD_GETTERS map via reflection
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_NONSTANDARD_GETTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMap<Class<?>, Map<String, String>> baseMap =
                (ConcurrentHashMap<Class<?>, Map<String, String>>) mapField.get(null);

        // Ensure a clean state for this test (remove any previous entry for the test class)
        baseMap.remove(testClass);
        assertFalse("Pre‑condition failed: map should not contain the test class", baseMap.containsKey(testClass));

        // Act – add a permanent non‑standard getter
        WriteOptionsBuilder.addPermanentNonStandardGetter(testClass, testField, testMethod);

        // Assert – the outer map now contains the class
        assertTrue("BASE_NONSTANDARD_GETTERS should contain the test class after addition", baseMap.containsKey(testClass));

        // Assert – the inner map contains the field → method mapping
        Map<String, String> innerMap = baseMap.get(testClass);
        assertNotNull("Inner map for the test class should not be null", innerMap);
        assertEquals("Method name stored for the field is incorrect", testMethod, innerMap.get(testField));

        // Cleanup – remove the test entry so other tests are not affected
        baseMap.remove(testClass);
        assertFalse("Cleanup failed: map should no longer contain the test class", baseMap.containsKey(testClass));
    }
}
