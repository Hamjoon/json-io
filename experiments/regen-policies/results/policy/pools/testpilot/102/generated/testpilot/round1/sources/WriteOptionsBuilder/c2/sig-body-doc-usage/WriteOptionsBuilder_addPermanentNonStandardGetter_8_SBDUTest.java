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
        // Arrange: define a test class, field name and method name
        Class<?> testClass = String.class;               // any class will do
        String fieldName = "myTestField";
        String methodName = "myTestMethod";

        // Act: invoke the static method under test
        WriteOptionsBuilder.addPermanentNonStandardGetter(testClass, fieldName, methodName);

        // Use reflection to obtain the private static map BASE_NONSTANDARD_GETTERS
        Field baseMapField = WriteOptionsBuilder.class.getDeclaredField("BASE_NONSTANDARD_GETTERS");
        baseMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMap<Class<?>, ConcurrentHashMap<String, String>> baseMap =
                (ConcurrentHashMap<Class<?>, ConcurrentHashMap<String, String>>) baseMapField.get(null);

        // Assert: the outer map contains an entry for the test class
        assertTrue("BASE_NONSTANDARD_GETTERS should contain the test class", baseMap.containsKey(testClass));

        // Retrieve the inner map for the test class
        Map<String, String> innerMap = baseMap.get(testClass);
        assertNotNull("Inner map for test class should not be null", innerMap);

        // Verify that the inner map contains the expected field->method mapping
        assertEquals("Method name should be stored for the given field", methodName, innerMap.get(fieldName));

        // Clean‑up: remove the test entry so it does not affect other tests
        innerMap.remove(fieldName);
        if (innerMap.isEmpty()) {
            baseMap.remove(testClass);
        }
    }
}
