package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentExcludedField_4_STest {

    // Simple dummy class used for testing the permanent exclusion mechanism
    public static class Dummy {
        public String secret;
        public String visible;
    }

    @Test
    public void testAddPermanentExcludedField() throws Exception {
        // Obtain the private static map that holds permanent excluded fields.
        // The field name in the current json‑io implementation is "permanentExcludedFields".
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("permanentExcludedFields");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> permanentMap = (Map<Class<?>, Set<String>>) mapField.get(null);

        // Ensure a clean state for the Dummy class before the test runs.
        permanentMap.remove(Dummy.class);

        // Call the method under test.
        WriteOptionsBuilder.addPermanentExcludedField(Dummy.class, "secret");

        // Verify that the map now contains an entry for Dummy.class.
        assertTrue("Map should contain the Dummy class after adding an excluded field",
                permanentMap.containsKey(Dummy.class));

        // Verify that the set of excluded field names for Dummy includes "secret".
        Set<String> excludedFields = permanentMap.get(Dummy.class);
        assertNotNull("Excluded fields set should not be null", excludedFields);
        assertTrue("Excluded fields set should contain the field name 'secret'",
                excludedFields.contains("secret"));

        // Adding the same field again should not create duplicate entries.
        int sizeBefore = excludedFields.size();
        WriteOptionsBuilder.addPermanentExcludedField(Dummy.class, "secret");
        int sizeAfter = excludedFields.size();
        assertEquals("Adding the same field again must not change the set size", sizeBefore, sizeAfter);
    }
}
