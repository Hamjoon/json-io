package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;
import java.util.concurrent.ConcurrentMap;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentExcludedField_4_SBTest {

    // Simple class used for testing – any class will do.
    private static class Sample {}

    @Test
    public void testAddPermanentExcludedField() throws Exception {
        // Arrange
        Class<?> testClass = Sample.class;
        String fieldName = "myTestField";

        // Ensure the map does not already contain an entry for the test class.
        // (We will clean up after the test anyway.)
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_EXCLUDED_FIELD_NAMES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentMap<Class<?>, Set<String>> baseExcludedMap =
                (ConcurrentMap<Class<?>, Set<String>>) mapField.get(null);
        baseExcludedMap.remove(testClass);

        // Act
        WriteOptionsBuilder.addPermanentExcludedField(testClass, fieldName);

        // Assert
        Set<String> excludedFields = baseExcludedMap.get(testClass);
        assertNotNull("The set of excluded fields for the class should have been created", excludedFields);
        assertTrue("The excluded fields set should contain the added field name",
                excludedFields.contains(fieldName));

        // Clean up – remove the test entry so other tests are not affected.
        baseExcludedMap.remove(testClass);
    }
}
