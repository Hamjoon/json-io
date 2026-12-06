package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;
import java.util.concurrent.ConcurrentMap;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNotImportedField_9_SBDTest {

    /** Simple class used only for testing the static registration of a not‑imported field. */
    private static class SampleClass {
        // no fields needed; the name is arbitrary
    }

    @Test
    public void testAddPermanentNotImportedField() throws Exception {
        // Arrange – pick a class and a field name to register
        Class<?> clazz = SampleClass.class;
        String fieldName = "ignoredField";

        // Use reflection to obtain the private static map that stores the registrations
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_NOT_IMPORTED_FIELDS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentMap<Class<?>, Set<String>> baseNotImportedFields =
                (ConcurrentMap<Class<?>, Set<String>>) mapField.get(null);

        // Ensure a clean state for this class (important when tests run in the same JVM)
        baseNotImportedFields.remove(clazz);

        // Pre‑condition: the map must not already contain an entry for the test class
        assertFalse("Map should not contain the test class before registration",
                baseNotImportedFields.containsKey(clazz));

        // Act – register the field as permanently not imported
        ReadOptionsBuilder.addPermanentNotImportedField(clazz, fieldName);

        // Assert – the map now contains the class and the field name is present in the associated set
        assertTrue("Map should contain the test class after registration",
                baseNotImportedFields.containsKey(clazz));
        assertTrue("Field set should contain the registered field name",
                baseNotImportedFields.get(clazz).contains(fieldName));

        // Clean‑up – remove the test entry so it does not affect other tests
        baseNotImportedFields.remove(clazz);
    }
}
