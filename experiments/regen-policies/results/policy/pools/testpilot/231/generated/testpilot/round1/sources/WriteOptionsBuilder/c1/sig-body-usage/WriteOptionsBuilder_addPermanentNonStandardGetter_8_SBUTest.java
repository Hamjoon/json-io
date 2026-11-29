package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNonStandardGetter_8_SBUTest {

    @Test
    public void testAddPermanentNonStandardGetter() throws Exception {
        // Arrange
        Class<?> testClass = String.class;               // any class is fine
        String fieldName = "myField";
        String methodName = "myMethod";

        // Act
        WriteOptionsBuilder.addPermanentNonStandardGetter(testClass, fieldName, methodName);

        // Use reflection to obtain the private static BASE_NONSTANDARD_GETTERS map
        Field baseMapField = WriteOptionsBuilder.class.getDeclaredField("BASE_NONSTANDARD_GETTERS");
        baseMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMap<Class<?>, ConcurrentHashMap<String, String>> baseMap =
                (ConcurrentHashMap<Class<?>, ConcurrentHashMap<String, String>>) baseMapField.get(null);

        // Assert that the map now contains the expected entry
        assertNotNull("BASE_NONSTANDARD_GETTERS should not be null", baseMap);
        ConcurrentHashMap<String, String> innerMap = baseMap.get(testClass);
        assertNotNull("Inner map for the test class should have been created", innerMap);
        assertEquals("Method name should be stored for the field", methodName, innerMap.get(fieldName));

        // Clean‑up: remove the test entry so it does not affect other tests
        innerMap.remove(fieldName);
        if (innerMap.isEmpty()) {
            baseMap.remove(testClass);
        }
    }
}
