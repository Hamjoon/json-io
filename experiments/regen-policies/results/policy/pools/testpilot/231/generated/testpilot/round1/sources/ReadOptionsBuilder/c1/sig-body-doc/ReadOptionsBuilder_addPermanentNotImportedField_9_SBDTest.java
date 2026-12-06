package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;
import java.util.concurrent.ConcurrentMap;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNotImportedField_9_SBDTest {

    // Simple class used only for testing the permanent not‑imported field registration.
    private static class TestClass {
        public String myField;
        public int otherField;
    }

    @Test
    public void testAddPermanentNotImportedField() throws Exception {
        // Ensure a clean state before the test runs.
        // The static map is package‑private; we obtain it via reflection.
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_NOT_IMPORTED_FIELDS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentMap<Class<?>, Set<String>> baseMap = (ConcurrentMap<Class<?>, Set<String>>) mapField.get(null);
        // Remove any leftover entries for the test class from previous runs.
        baseMap.remove(TestClass.class);

        try {
            // Add a permanent not‑imported field.
            ReadOptionsBuilder.addPermanentNotImportedField(TestClass.class, "myField");

            // Verify that the map now contains an entry for TestClass.
            assertTrue("BASE_NOT_IMPORTED_FIELDS should contain the test class",
                    baseMap.containsKey(TestClass.class));

            // Verify that the set for TestClass contains the field name we added.
            Set<String> fields = baseMap.get(TestClass.class);
            assertNotNull("Field set for TestClass should not be null", fields);
            assertTrue("Field set should contain 'myField'", fields.contains("myField"));

            // Adding a second field should augment the same set, not replace it.
            ReadOptionsBuilder.addPermanentNotImportedField(TestClass.class, "otherField");
            assertTrue("Field set should now also contain 'otherField'", fields.contains("otherField"));
            assertEquals("Field set should contain exactly two entries", 2, fields.size());
        } finally {
            // Clean up to avoid side effects on other tests.
            baseMap.remove(TestClass.class);
        }
    }
}
