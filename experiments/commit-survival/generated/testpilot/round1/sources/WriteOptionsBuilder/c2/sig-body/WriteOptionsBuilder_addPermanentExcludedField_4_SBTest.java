package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentExcludedField_4_SBTest {

    // Simple dummy class used for testing
    private static class DummyClass {
        public String secret;
        public String other;
    }

    @Test
    public void testAddPermanentExcludedField() throws Exception {
        // Obtain the private static BASE_EXCLUDED_FIELD_NAMES map via reflection
        Field baseMapField = WriteOptionsBuilder.class.getDeclaredField("BASE_EXCLUDED_FIELD_NAMES");
        baseMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> baseMap = (Map<Class<?>, Set<String>>) baseMapField.get(null);

        // Ensure a clean state for DummyClass before the test
        Set<String> beforeSet = baseMap.remove(DummyClass.class);
        if (beforeSet != null) {
            beforeSet.clear();
        }

        try {
            // Verify that the map does not yet contain an entry for DummyClass
            assertNull("Map should not contain DummyClass before adding", baseMap.get(DummyClass.class));

            // Add a permanent excluded field
            WriteOptionsBuilder.addPermanentExcludedField(DummyClass.class, "secret");

            // Retrieve the set for DummyClass and verify it contains the added field name
            Set<String> excludedSet = baseMap.get(DummyClass.class);
            assertNotNull("Excluded set should be created for DummyClass", excludedSet);
            assertTrue("Excluded set should contain 'secret'", excludedSet.contains("secret"));

            // Add another field and verify both are present
            WriteOptionsBuilder.addPermanentExcludedField(DummyClass.class, "other");
            assertTrue("Excluded set should still contain 'secret'", excludedSet.contains("secret"));
            assertTrue("Excluded set should now contain 'other'", excludedSet.contains("other"));
            assertEquals("Excluded set should contain exactly 2 entries", 2, excludedSet.size());
        } finally {
            // Clean up: remove the test entry to avoid side‑effects on other tests
            baseMap.remove(DummyClass.class);
        }
    }
}
