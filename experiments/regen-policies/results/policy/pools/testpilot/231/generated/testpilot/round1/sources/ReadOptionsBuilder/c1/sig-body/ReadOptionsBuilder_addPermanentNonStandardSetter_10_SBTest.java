package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNonStandardSetter_10_SBTest {

    @Test
    public void testAddPermanentNonStandardSetter() throws Exception {
        // Arrange: pick a test class and field/alias names
        Class<?> testClass = SampleClass.class;
        String fieldName = "someField";
        String alias = "someAlias";

        // Access the private static BASE_NONSTANDARD_SETTERS map via reflection
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_NONSTANDARD_SETTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> baseMap = (Map<Class<?>, Map<String, String>>) mapField.get(null);

        // Ensure a clean state for the test class
        baseMap.remove(testClass);

        // Act: add a permanent non‑standard setter
        ReadOptionsBuilder.addPermanentNonStandardSetter(testClass, fieldName, alias);

        // Assert: the outer map now contains an entry for the test class
        assertTrue("BASE_NONSTANDARD_SETTERS should contain the test class", baseMap.containsKey(testClass));

        // Assert: the inner map contains the correct field‑to‑alias mapping
        Map<String, String> innerMap = baseMap.get(testClass);
        assertNotNull("Inner map for test class should not be null", innerMap);
        assertEquals("Alias should be stored correctly", alias, innerMap.get(fieldName));

        // Cleanup: remove the test entry so other tests are not affected
        baseMap.remove(testClass);
    }

    // Simple dummy class used only for testing purposes
    private static class SampleClass {
        // No members needed; the class merely provides a distinct Class<?> token
    }
}
