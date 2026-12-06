package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentExcludedField_4_SBDTest {

    /**
     * Simple POJO used for the test.  It contains two fields – one that will be
     * permanently excluded and one that should remain visible to the serializer.
     */
    public static class TestClass {
        public String secret = "top‑secret";
        public String visible = "public";
    }

    @Test
    public void testAddPermanentExcludedField() throws Exception {
        // -----------------------------------------------------------------
        // 1.  Obtain the private static map that holds the permanent exclusions
        // -----------------------------------------------------------------
        java.lang.reflect.Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_EXCLUDED_FIELD_NAMES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> baseExcludedMap = (Map<Class<?>, Set<String>>) mapField.get(null);

        // Ensure a clean state for this test (remove any previous entry for TestClass)
        Set<String> previous = baseExcludedMap.remove(TestClass.class);

        try {
            // -----------------------------------------------------------------
            // 2.  Add a permanent excluded field for TestClass
            // -----------------------------------------------------------------
            WriteOptionsBuilder.addPermanentExcludedField(TestClass.class, "secret");

            // Verify that the static map now contains the entry
            Set<String> excludedNames = baseExcludedMap.get(TestClass.class);
            assertNotNull("The class entry should exist in the permanent exclusion map", excludedNames);
            assertTrue("The field name 'secret' must be recorded as permanently excluded",
                    excludedNames.contains("secret"));

            // -----------------------------------------------------------------
            // 3.  Build a fresh WriteOptions instance and confirm the filter works
            // -----------------------------------------------------------------
            WriteOptions options = new WriteOptionsBuilder().build();
            FieldFilter filter = options.getFieldFilter();

            Field secretField = TestClass.class.getDeclaredField("secret");
            Field visibleField = TestClass.class.getDeclaredField("visible");

            // The permanent exclusion should cause the filter to reject the 'secret' field
            assertFalse("The permanently excluded field must be filtered out",
                    filter.include(secretField));

            // A non‑excluded field must be allowed
            assertTrue("A non‑excluded field must be included by the filter",
                    filter.include(visibleField));
        } finally {
            // -----------------------------------------------------------------
            // 4.  Clean up – restore the map to its original state so other tests are unaffected
            // -----------------------------------------------------------------
            if (previous != null) {
                baseExcludedMap.put(TestClass.class, previous);
            } else {
                baseExcludedMap.remove(TestClass.class);
            }
        }
    }
}
