package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNotImportedField_9_STest {

    /**
     * Helper that clears the static map that holds the permanent not‑imported fields.
     */
    private static void clearPermanentNotImportedFields() throws Exception {
        java.lang.reflect.Field f = ReadOptionsBuilder.class.getDeclaredField("permanentNotImportedFields");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> map = (Map<Class<?>, Set<String>>) f.get(null);
        map.clear();
    }

    @Test
    public void testAddPermanentNotImportedField() throws Exception {
        // Ensure a clean state before the test runs.
        clearPermanentNotImportedFields();

        // Simple POJO used for the test.
        class Dummy {
            public int value;
        }

        String json = "{\"value\":123}";

        // 1. Without any permanent not‑imported field the value should be populated.
        Dummy d1 = JsonReader.jsonToJava(json, Dummy.class);
        assertEquals("Without registration the field must be imported", 123, d1.value);

        // 2. Register the field as permanently not‑imported.
        ReadOptionsBuilder.addPermanentNotImportedField(Dummy.class, "value");

        // 3. Verify that the internal static map now contains the registration.
        java.lang.reflect.Field mapField = ReadOptionsBuilder.class.getDeclaredField("permanentNotImportedFields");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> map = (Map<Class<?>, Set<String>>) mapField.get(null);
        assertTrue("Map must contain the Dummy class entry", map.containsKey(Dummy.class));
        assertTrue("Map entry for Dummy must contain the field name 'value'",
                map.get(Dummy.class).contains("value"));

        // 4. After registration the same JSON should be read with the field ignored.
        Dummy d2 = JsonReader.jsonToJava(json, Dummy.class);
        assertEquals("Field 'value' should be ignored and remain at its default (0)", 0, d2.value);

        // Clean up so other tests are not affected.
        clearPermanentNotImportedFields();
    }
}
