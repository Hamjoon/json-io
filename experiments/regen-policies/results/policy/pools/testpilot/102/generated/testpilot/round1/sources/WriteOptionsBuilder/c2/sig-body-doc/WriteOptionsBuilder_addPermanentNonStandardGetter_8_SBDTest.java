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
        // Arrange – pick a class that is unlikely to be used elsewhere in the test suite
        Class<?> testClass = String.class;
        String fieldName = "customField";
        String methodName = "customMethod";

        // Act – add the non‑standard getter
        WriteOptionsBuilder.addPermanentNonStandardGetter(testClass, fieldName, methodName);

        // Use reflection to obtain the private static map that stores the registrations
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_NONSTANDARD_GETTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> baseMap = (Map<Class<?>, Map<String, String>>) mapField.get(null);

        try {
            // Assert – the outer map contains an entry for the test class
            assertThat("BASE_NONSTANDARD_GETTERS should contain the test class",
                    baseMap, hasKey(testClass));

            // Assert – the inner map contains the expected field‑to‑method mapping
            Map<String, String> innerMap = baseMap.get(testClass);
            assertNotNull("Inner map for test class must not be null", innerMap);
            assertThat("Inner map should contain the field name",
                    innerMap.keySet(), hasItem(fieldName));
            assertEquals("Method name should match the one supplied",
                    methodName, innerMap.get(fieldName));

            // Additional sanity check – adding another field for the same class merges correctly
            String secondField = "anotherField";
            String secondMethod = "anotherMethod";
            WriteOptionsBuilder.addPermanentNonStandardGetter(testClass, secondField, secondMethod);
            assertThat(innerMap.keySet(), hasItems(fieldName, secondField));
            assertEquals(secondMethod, innerMap.get(secondField));
        } finally {
            // Clean‑up – remove the test class entry so other tests are not affected
            baseMap.remove(testClass);
        }
    }
}
