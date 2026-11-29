package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentExcludedField_4_SBDTest {

    /** Simple class used only for the test – it contains a field that we will mark as permanently excluded. */
    private static class Dummy {
        public String secret;
        public String other;
    }

    @Test
    public void testAddPermanentExcludedField() throws Exception {
        // -----------------------------------------------------------------
        // 1. Obtain the private static map that holds the permanent exclusions.
        // -----------------------------------------------------------------
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_EXCLUDED_FIELD_NAMES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> baseMap = (Map<Class<?>, Set<String>>) mapField.get(null);

        // -----------------------------------------------------------------
        // 2. Ensure a clean state for the Dummy class (remove any prior entry).
        // -----------------------------------------------------------------
        Set<String> before = baseMap.remove(Dummy.class);
        if (before != null) {
            // If there were previous entries, put them back after the test.
        }

        try {
            // -----------------------------------------------------------------
            // 3. Call the method under test.
            // -----------------------------------------------------------------
            WriteOptionsBuilder.addPermanentExcludedField(Dummy.class, "secret");

            // -----------------------------------------------------------------
            // 4. Verify that the static map now contains the expected entry.
            // -----------------------------------------------------------------
            Set<String> excluded = baseMap.get(Dummy.class);
            assertNotNull("The class entry should exist in the permanent exclusion map", excluded);
            assertTrue("The field name 'secret' should be recorded as permanently excluded",
                    excluded.contains("secret"));
        } finally {
            // -----------------------------------------------------------------
            // 5. Clean up – remove the test entry so other tests are not affected.
            // -----------------------------------------------------------------
            baseMap.remove(Dummy.class);
            // Restore any previous state (if there was one).
            if (before != null) {
                baseMap.put(Dummy.class, before);
            }
        }
    }
}
