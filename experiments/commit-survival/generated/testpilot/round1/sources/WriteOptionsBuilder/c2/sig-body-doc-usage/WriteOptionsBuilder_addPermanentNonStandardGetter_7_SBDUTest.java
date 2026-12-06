package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNonStandardGetter_7_SBDUTest {

    @Test
    public void testAddPermanentNonStandardGetter() throws Exception {
        // Arrange: choose a class and dummy field/method names
        Class<?> targetClass = String.class;          // any class will do
        String fieldName = "dummyField";
        String methodName = "dummyMethod";

        // Act: invoke the static method under test
        WriteOptionsBuilder.addPermanentNonStandardGetter(targetClass, fieldName, methodName);

        // Use reflection to obtain the private static map BASE_NONSTANDARD_GETTERS
        Field baseMapField = WriteOptionsBuilder.class.getDeclaredField("BASE_NONSTANDARD_GETTERS");
        baseMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMap<Class<?>, ConcurrentHashMap<String, String>> baseMap =
                (ConcurrentHashMap<Class<?>, ConcurrentHashMap<String, String>>) baseMapField.get(null);

        // Assert: the map contains the expected entry
        assertNotNull("BASE_NONSTANDARD_GETTERS should not be null", baseMap);
        ConcurrentHashMap<String, String> classMap = baseMap.get(targetClass);
        assertNotNull("Class entry should exist after adding a non‑standard getter", classMap);
        assertEquals("Method name should be stored correctly for the field",
                methodName, classMap.get(fieldName));

        // Clean‑up: remove the test entry so it does not affect other tests
        try {
            classMap.remove(fieldName);
            if (classMap.isEmpty()) {
                baseMap.remove(targetClass);
            }
        } finally {
            // Ensure the reflective field is no longer accessible (good practice)
            baseMapField.setAccessible(false);
        }
    }
}
