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
        // Arrange: pick a class and define a field/method pair
        Class<?> targetClass = String.class;               // any class will do
        String fieldName = "myTestField";
        String methodName = "myTestMethod";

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
        assertNotNull("Class entry should exist in BASE_NONSTANDARD_GETTERS", classMap);
        assertEquals("Method name should be stored for the field", methodName, classMap.get(fieldName));

        // Cleanup: remove the test entry to avoid side‑effects for other tests
        classMap.remove(fieldName);
        if (classMap.isEmpty()) {
            baseMap.remove(targetClass);
        }
    }
}
