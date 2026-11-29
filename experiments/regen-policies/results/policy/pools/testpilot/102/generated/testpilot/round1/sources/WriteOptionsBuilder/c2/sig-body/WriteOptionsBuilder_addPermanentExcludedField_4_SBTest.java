package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link WriteOptionsBuilder#addPermanentExcludedField(Class, String)}.
 */
public class WriteOptionsBuilder_addPermanentExcludedField_4_SBTest {

    // Simple class used for testing – the actual field does not need to exist.
    private static class Sample {
        public String secret;
        public String other;
    }

    @Test
    public void testAddPermanentExcludedField() throws Exception {
        // Obtain the private static map that stores the permanent exclusions.
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_EXCLUDED_FIELD_NAMES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> baseExcludedMap = (Map<Class<?>, Set<String>>) mapField.get(null);

        // Ensure a clean state for the test class.
        baseExcludedMap.remove(Sample.class);

        // Verify that the map does not yet contain an entry for Sample.
        assertFalse("Map should not contain Sample before adding.", baseExcludedMap.containsKey(Sample.class));

        // Add the first excluded field.
        WriteOptionsBuilder.addPermanentExcludedField(Sample.class, "secret");

        // Verify that the entry now exists and contains the correct field name.
        assertTrue("Map should contain Sample after adding.", baseExcludedMap.containsKey(Sample.class));
        Set<String> excludedFields = baseExcludedMap.get(Sample.class);
        assertNotNull("Excluded fields set should not be null.", excludedFields);
        assertTrue("Excluded set should contain 'secret'.", excludedFields.contains("secret"));

        // Add a second excluded field and verify it is added to the same set.
        WriteOptionsBuilder.addPermanentExcludedField(Sample.class, "other");
        assertTrue("Excluded set should contain 'other' after second addition.", excludedFields.contains("other"));
        assertEquals("Excluded set should contain exactly two entries.", 2, excludedFields.size());

        // Clean up – remove the test entry so it does not affect other tests.
        baseExcludedMap.remove(Sample.class);
        assertFalse("Map should be clean after removal.", baseExcludedMap.containsKey(Sample.class));
    }
}
