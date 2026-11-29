package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNonStandardGetter_7_SBUTest {

    @Test
    public void testAddPermanentNonStandardGetter() throws Exception {
        // Arrange – pick a class and a fake field/method pair
        Class<?> targetClass = String.class;
        String fieldName = "lengthAlias";
        String methodName = "length";

        // Access the private static map that stores the permanent non‑standard getters
        Field baseMapField = WriteOptionsBuilder.class.getDeclaredField("BASE_NONSTANDARD_GETTERS");
        baseMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> baseMap = (Map<Class<?>, Map<String, String>>) baseMapField.get(null);

        // Ensure a clean state for the class under test
        baseMap.remove(targetClass);

        // Act – add the permanent non‑standard getter
        WriteOptionsBuilder.addPermanentNonStandardGetter(targetClass, fieldName, methodName);

        // Assert – the outer map now contains an entry for the class
        assertTrue("BASE_NONSTANDARD_GETTERS should contain the target class", baseMap.containsKey(targetClass));

        // Retrieve the inner map and verify the field‑to‑method mapping
        Map<String, String> innerMap = baseMap.get(targetClass);
        assertNotNull("Inner map for the target class should not be null", innerMap);
        assertEquals("Method name should be stored for the field", methodName, innerMap.get(fieldName));

        // Clean‑up – remove the test data so it does not affect other tests
        baseMap.remove(targetClass);
    }
}
