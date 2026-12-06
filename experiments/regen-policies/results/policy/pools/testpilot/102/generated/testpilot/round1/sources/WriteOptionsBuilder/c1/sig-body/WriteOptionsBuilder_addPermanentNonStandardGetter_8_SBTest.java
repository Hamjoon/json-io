package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNonStandardGetter_8_SBTest {

    // Simple class used only for testing – it does not need any members.
    private static class Sample {}

    @Test
    public void testAddPermanentNonStandardGetter() throws Exception {
        // Arrange
        Class<?> clazz = Sample.class;
        String fieldName = "testField";
        String methodName = "getTestField";

        // Ensure the map is clean before we start (in case other tests have polluted it)
        clearEntry(clazz);

        // Act
        WriteOptionsBuilder.addPermanentNonStandardGetter(clazz, fieldName, methodName);

        // Assert – use reflection to inspect the private static map inside WriteOptionsBuilder
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_NONSTANDARD_GETTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> baseMap = (Map<Class<?>, Map<String, String>>) mapField.get(null);

        assertNotNull("BASE_NONSTANDARD_GETTERS should not be null", baseMap);
        Map<String, String> innerMap = baseMap.get(clazz);
        assertNotNull("Inner map for the test class should have been created", innerMap);
        assertEquals("Method name should be stored for the given field", methodName, innerMap.get(fieldName));

        // Clean‑up – remove the entry so the test does not affect other tests
        clearEntry(clazz);
    }

    /**
     * Helper that removes any entry for the given class from the private
     * BASE_NONSTANDARD_GETTERS map.
     */
    private void clearEntry(Class<?> clazz) throws Exception {
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_NONSTANDARD_GETTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> baseMap = (Map<Class<?>, Map<String, String>>) mapField.get(null);
        if (baseMap != null) {
            baseMap.remove(clazz);
        }
    }
}
