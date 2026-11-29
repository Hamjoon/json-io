package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentExcludedField_4_SBTest {

    // Simple dummy class used for testing
    public static class Dummy {
        public int secret;
        public int other;
    }

    @Test
    public void testAddPermanentExcludedField() throws Exception {
        // Ensure a clean state before the test
        clearPermanentExclusions(Dummy.class);

        // Add first excluded field
        WriteOptionsBuilder.addPermanentExcludedField(Dummy.class, "secret");

        // Verify internal map contains the entry
        Map<Class<?>, Set<String>> map = getBaseExcludedFieldNamesMap();
        assertTrue("Map should contain Dummy class after first addition", map.containsKey(Dummy.class));
        Set<String> fields = map.get(Dummy.class);
        assertNotNull("Field set for Dummy should not be null", fields);
        assertTrue("Field set should contain 'secret'", fields.contains("secret"));
        assertEquals("Field set should contain exactly one entry", 1, fields.size());

        // Add second excluded field
        WriteOptionsBuilder.addPermanentExcludedField(Dummy.class, "other");

        // Verify both fields are present and no duplicates
        map = getBaseExcludedFieldNamesMap(); // re‑fetch in case of internal changes
        fields = map.get(Dummy.class);
        assertNotNull("Field set for Dummy should still exist", fields);
        assertTrue("Field set should contain 'secret'", fields.contains("secret"));
        assertTrue("Field set should contain 'other'", fields.contains("other"));
        assertEquals("Field set should contain exactly two entries", 2, fields.size());

        // Clean up after test to avoid side effects on other tests
        clearPermanentExclusions(Dummy.class);
    }

    /**
     * Uses reflection to obtain the private static BASE_EXCLUDED_FIELD_NAMES map from WriteOptionsBuilder.
     */
    @SuppressWarnings("unchecked")
    private Map<Class<?>, Set<String>> getBaseExcludedFieldNamesMap() throws Exception {
        Field field = WriteOptionsBuilder.class.getDeclaredField("BASE_EXCLUDED_FIELD_NAMES");
        field.setAccessible(true);
        return (Map<Class<?>, Set<String>>) field.get(null);
    }

    /**
     * Removes any permanent exclusions for the given class to keep test isolation.
     */
    private void clearPermanentExclusions(Class<?> clazz) throws Exception {
        Map<Class<?>, Set<String>> map = getBaseExcludedFieldNamesMap();
        map.remove(clazz);
    }
}
