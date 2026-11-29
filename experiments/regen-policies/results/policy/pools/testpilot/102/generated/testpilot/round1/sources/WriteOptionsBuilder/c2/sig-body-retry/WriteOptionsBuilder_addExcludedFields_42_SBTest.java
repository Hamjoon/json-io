package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addExcludedFields_42_SBTest {

    // Simple POJO used for the test
    public static class Sample {
        public String a;
        public String b;
    }

    @Test
    public void testAddExcludedFields() throws Exception {
        // First map – exclude field "a" from Sample
        Map<Class<?>, Collection<String>> first = new HashMap<>();
        first.put(Sample.class, Arrays.asList("a"));

        // Second map – exclude field "b" from Sample
        Map<Class<?>, Collection<String>> second = new HashMap<>();
        second.put(Sample.class, Arrays.asList("b"));

        // Build the options and add the two maps
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addExcludedFields(first);
        builder.addExcludedFields(second);

        // Use reflection to obtain the internal excluded‑fields map.
        // The field is named "excludedFields" in the current implementation,
        // but we also keep a fallback heuristic in case the name changes.
        Field excludedField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            // Prefer the field that explicitly mentions "excluded"
            if (f.getName().toLowerCase().contains("excluded")
                    && Map.class.isAssignableFrom(f.getType())) {
                excludedField = f;
                break;
            }
        }
        // Fallback: first Map‑typed field (original heuristic)
        if (excludedField == null) {
            for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
                if (Map.class.isAssignableFrom(f.getType())) {
                    excludedField = f;
                    break;
                }
            }
        }

        assertNotNull("Could not locate the internal excluded‑fields map via reflection", excludedField);
        excludedField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Collection<String>> internalMap =
                (Map<Class<?>, Collection<String>>) excludedField.get(builder);

        // Verify that the map contains the Sample class entry
        assertTrue("Internal map should contain Sample class as a key", internalMap.containsKey(Sample.class));

        // Verify that both field names are present (order is not important)
        Collection<String> excludedNames = internalMap.get(Sample.class);
        assertNotNull("Excluded field collection for Sample should not be null", excludedNames);
        assertEquals("Excluded field collection should contain exactly 2 entries", 2, excludedNames.size());
        assertTrue("Excluded fields should contain 'a'", excludedNames.contains("a"));
        assertTrue("Excluded fields should contain 'b'", excludedNames.contains("b"));
    }
}
