package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentExcludedField_4_SBDTest {

    // Simple dummy class used for testing
    private static class Dummy {
        public String secret;
        public String other;
    }

    @Test
    public void testAddPermanentExcludedField() throws Exception {
        // -----------------------------------------------------------------
        // 1. Obtain the private static map that stores the permanent exclusions
        // -----------------------------------------------------------------
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_EXCLUDED_FIELD_NAMES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> baseExcludedMap = (Map<Class<?>, Set<String>>) mapField.get(null);

        // Ensure a clean state for the test class
        baseExcludedMap.remove(Dummy.class);

        // -----------------------------------------------------------------
        // 2. Verify that the map does not contain an entry for Dummy yet
        // -----------------------------------------------------------------
        assertFalse("Map should not contain Dummy before adding", baseExcludedMap.containsKey(Dummy.class));

        // -----------------------------------------------------------------
        // 3. Add a permanent excluded field and verify the internal state
        // -----------------------------------------------------------------
        WriteOptionsBuilder.addPermanentExcludedField(Dummy.class, "secret");

        Set<String> excludedSet = baseExcludedMap.get(Dummy.class);
        assertNotNull("Excluded set should be created for Dummy", excludedSet);
        assertTrue("Excluded set should contain 'secret'", excludedSet.contains("secret"));
        assertEquals("Only one field should be present", 1, excludedSet.size());

        // -----------------------------------------------------------------
        // 4. Add a second field and verify that both are present
        // -----------------------------------------------------------------
        WriteOptionsBuilder.addPermanentExcludedField(Dummy.class, "other");

        excludedSet = baseExcludedMap.get(Dummy.class);
        assertNotNull("Excluded set should still exist for Dummy", excludedSet);
        assertTrue("Excluded set should contain 'secret'", excludedSet.contains("secret"));
        assertTrue("Excluded set should contain 'other'", excludedSet.contains("other"));
        assertEquals("Two fields should be present", 2, excludedSet.size());

        // -----------------------------------------------------------------
        // 5. Clean up – remove the test entry so other tests are not affected
        // -----------------------------------------------------------------
        baseExcludedMap.remove(Dummy.class);
        assertFalse("Map should be clean after removal", baseExcludedMap.containsKey(Dummy.class));
    }
}
