package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_addPermanentNonStandardGetter_8_SBDTest {

    @Test
    public void testAddPermanentNonStandardGetter() throws Exception {
        // Arrange – pick a class and define a field/method pair
        Class<?> testClass = String.class;               // any class will do
        String fieldName = "myField";
        String methodName = "myMethod";

        // Access the private static map that stores the non‑standard getters
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_NONSTANDARD_GETTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> baseMap = (Map<Class<?>, Map<String, String>>) mapField.get(null);

        // Ensure a clean state before the test
        Map<String, String> before = baseMap.remove(testClass);
        try {
            // Act – add the non‑standard getter
            WriteOptionsBuilder.addPermanentNonStandardGetter(testClass, fieldName, methodName);

            // Assert – the outer map now contains an entry for the test class
            assertThat("BASE_NONSTANDARD_GETTERS should contain the test class",
                    baseMap, hasKey(testClass));

            // The inner map should contain the field → method mapping
            Map<String, String> inner = baseMap.get(testClass);
            assertNotNull("Inner map for test class must not be null", inner);
            assertThat("Inner map should contain the field name",
                    inner.keySet(), hasItem(fieldName));
            assertEquals("Method name should be stored correctly",
                    methodName, inner.get(fieldName));

            // Adding a second field for the same class should not replace the first entry
            String secondField = "secondField";
            String secondMethod = "secondMethod";
            WriteOptionsBuilder.addPermanentNonStandardGetter(testClass, secondField, secondMethod);
            assertThat(inner.keySet(), hasItems(fieldName, secondField));
            assertEquals(methodName, inner.get(fieldName));
            assertEquals(secondMethod, inner.get(secondField));
        } finally {
            // Cleanup – restore original state to avoid side‑effects for other tests
            if (before != null) {
                baseMap.put(testClass, before);
            } else {
                baseMap.remove(testClass);
            }
        }
    }
}
