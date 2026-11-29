package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNotImportedField_9_SBDTest {

    /** Simple class used only for testing. */
    private static class Sample {
        // no fields needed; we will refer to a fictitious field name
    }

    /**
     * Verifies that {@link ReadOptionsBuilder#addPermanentNotImportedField(Class, String)} correctly registers
     * the supplied field name for the supplied class in the internal {@code BASE_NOT_IMPORTED_FIELDS} map.
     */
    @Test
    public void testAddPermanentNotImportedField() throws Exception {
        // Arrange
        Class<?> targetClass = Sample.class;
        String fieldName = "nonExistentField";

        // Obtain the private static map that holds the permanent not‑imported fields.
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_NOT_IMPORTED_FIELDS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> baseNotImportedFields =
                (Map<Class<?>, Set<String>>) mapField.get(null);

        // Ensure a clean state for this test (remove any previous entry for the test class).
        Set<String> previous = baseNotImportedFields.remove(targetClass);
        if (previous != null) {
            previous.clear();
        }

        // Pre‑condition: the map must not contain the class yet.
        assertFalse("Map should not contain the class before the call",
                baseNotImportedFields.containsKey(targetClass));

        // Act
        ReadOptionsBuilder.addPermanentNotImportedField(targetClass, fieldName);

        // Assert
        assertTrue("Map should contain the class after the call",
                baseNotImportedFields.containsKey(targetClass));

        Set<String> fields = baseNotImportedFields.get(targetClass);
        assertNotNull("Field set for the class must not be null", fields);
        assertTrue("Field set must contain the added field name", fields.contains(fieldName));

        // Clean‑up: remove the test entry so it does not affect other tests.
        baseNotImportedFields.remove(targetClass);
    }
}
