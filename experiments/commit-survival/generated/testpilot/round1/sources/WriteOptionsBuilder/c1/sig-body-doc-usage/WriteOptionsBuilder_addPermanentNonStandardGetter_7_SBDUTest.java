package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNonStandardGetter_7_SBDUTest {

    @Test
    public void testAddPermanentNonStandardGetter() throws Exception {
        // Arrange: pick a test class and field/method names
        Class<?> testClass = String.class; // any class will do
        String fieldName = "myTestField";
        String methodName = "myTestMethod";

        // Use reflection to obtain the private static BASE_NONSTANDARD_GETTERS map
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_NONSTANDARD_GETTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentMap<Class<?>, Map<String, String>> baseMap =
                (ConcurrentMap<Class<?>, Map<String, String>>) mapField.get(null);

        // Ensure a clean state for this test
        baseMap.clear();

        // Act: add the permanent non‑standard getter
        WriteOptionsBuilder.addPermanentNonStandardGetter(testClass, fieldName, methodName);

        // Assert: the map now contains the expected entry
        assertTrue("BASE_NONSTANDARD_GETTERS should contain the test class",
                baseMap.containsKey(testClass));
        Map<String, String> innerMap = baseMap.get(testClass);
        assertNotNull("Inner map for the test class should not be null", innerMap);
        assertEquals("Method name should be stored under the field name",
                methodName, innerMap.get(fieldName));

        // Additional check: adding another field for the same class does not overwrite the first
        String secondField = "secondField";
        String secondMethod = "secondMethod";
        WriteOptionsBuilder.addPermanentNonStandardGetter(testClass, secondField, secondMethod);
        assertEquals("First field should remain unchanged",
                methodName, innerMap.get(fieldName));
        assertEquals("Second field should be added correctly",
                secondMethod, innerMap.get(secondField));
    }
}
