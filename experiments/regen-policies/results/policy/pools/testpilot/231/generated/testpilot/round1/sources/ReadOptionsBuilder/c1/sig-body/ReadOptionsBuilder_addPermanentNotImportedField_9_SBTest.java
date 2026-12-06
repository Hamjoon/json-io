package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;
import java.util.concurrent.ConcurrentMap;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNotImportedField_9_SBTest {

    @Test
    public void testAddPermanentNotImportedField() throws Exception {
        // Arrange: pick a class and a field name that is unlikely to be used elsewhere
        Class<?> testClass = String.class;
        String fieldName = "myPermanentNotImportedField";

        // Use reflection to obtain the private static map that stores the permanent not‑imported fields
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_NOT_IMPORTED_FIELDS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentMap<Class<?>, Set<String>> baseNotImportedFields =
                (ConcurrentMap<Class<?>, Set<String>>) mapField.get(null);

        // Ensure a clean state before the test
        baseNotImportedFields.remove(testClass);

        // Act: add the permanent not‑imported field
        ReadOptionsBuilder.addPermanentNotImportedField(testClass, fieldName);

        // Assert: the map now contains an entry for the class with the expected field name
        assertTrue("Map should contain the test class after adding a field",
                baseNotImportedFields.containsKey(testClass));

        Set<String> fields = baseNotImportedFields.get(testClass);
        assertNotNull("Field set for the test class should not be null", fields);
        assertTrue("Field set should contain the added field name", fields.contains(fieldName));

        // Act again: add a second field for the same class and verify both are present
        String secondField = "anotherField";
        ReadOptionsBuilder.addPermanentNotImportedField(testClass, secondField);
        assertTrue("Field set should contain the second added field name", fields.contains(secondField));
        assertEquals("Field set should contain exactly two entries", 2, fields.size());

        // Clean up: remove the test entry so it does not affect other tests
        baseNotImportedFields.remove(testClass);
    }
}
