package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNotImportedField_9_STest {

    // Simple dummy class used for the test
    public static class Dummy {
        public int ignored;
    }

    @Test
    public void testAddPermanentNotImportedField() throws Exception {
        // -----------------------------------------------------------------
        // Obtain the private static map that stores the permanent not‑imported fields.
        // The field name in json‑io is "permanentNotImportedFields".
        // -----------------------------------------------------------------
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("permanentNotImportedFields");
        mapField.setAccessible(true);

        @SuppressWarnings("unchecked")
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
