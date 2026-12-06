package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNotImportedField_9_STest {

    // Simple dummy class used for the test
    public static class Dummy {
        public int ignored;
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testAddPermanentNotImportedField() throws Exception {
        // -----------------------------------------------------------------
        // Locate the private static map that stores the permanent not‑imported fields.
        // The exact field name may change between library versions, so we locate it
        // dynamically by searching for a static field of type Map.
        // -----------------------------------------------------------------
        Field mapField = null;
        for (Field f : ReadOptionsBuilder.class.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers()) && Map.class.isAssignableFrom(f.getType())) {
                mapField = f;
                break;
            }
        }
        assertNotNull("Could not locate the permanent not‑imported fields map in ReadOptionsBuilder", mapField);
        mapField.setAccessible(true);

        Map<Class<?>, Set<String>> permanentMap = (Map<Class<?>, Set<String>>) mapField.get(null);
        // Ensure a clean state before the test runs
        permanentMap.clear();

        // -----------------------------------------------------------------
        // Invoke the static method under test
        // -----------------------------------------------------------------
        ReadOptionsBuilder.addPermanentNotImportedField(Dummy.class, "ignored");

        // -----------------------------------------------------------------
        // Verify that the map now contains the expected entry
        // -----------------------------------------------------------------
        assertTrue("Map should contain the Dummy class as a key", permanentMap.containsKey(Dummy.class));
        Set<String> fields = permanentMap.get(Dummy.class);
        assertNotNull("Field set for Dummy class should not be null", fields);
        assertTrue("Field set should contain the name 'ignored'", fields.contains("ignored"));
        assertEquals("Field set should contain exactly one entry", 1, fields.size());

        // Clean up for any subsequent tests
        permanentMap.clear();
    }
}
