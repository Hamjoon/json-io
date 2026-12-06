package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addExcludedFields_40_SBDTest {

    // Simple POJO used for the test
    public static class TestClass {
        public int a;
        public String b;
        public double c;
    }

    /**
     * Helper that obtains the internal map that stores the excluded fields.
     * The implementation of {@code WriteOptionsBuilder} has changed over time
     * (field name, visibility, or a public accessor).  This method first tries
     * to call a public {@code getExcludedFields()} method; if that does not
     * exist it falls back to reflection, trying the possible field names that
     * have been used in the library.
     */
    @SuppressWarnings("unchecked")
    private static Map<Class<?>, Collection<String>> getInternalExcludedMap(WriteOptionsBuilder builder) throws Exception {
        // 1. Prefer a public accessor if it exists
        try {
            Method accessor = WriteOptionsBuilder.class.getMethod("getExcludedFields");
            Object result = accessor.invoke(builder);
            return (Map<Class<?>, Collection<String>>) result;
        } catch (NoSuchMethodException ignored) {
            // continue to reflection fallback
        }

        // 2. Try known field names via reflection
        String[] possibleNames = {"excludedFields", "excludedFieldsMap", "excludedFieldsSet"};
        for (String name : possibleNames) {
            try {
                Field f = WriteOptionsBuilder.class.getDeclaredField(name);
                f.setAccessible(true);
                return (Map<Class<?>, Collection<String>>) f.get(builder);
            } catch (NoSuchFieldException ignored) {
                // try next name
            }
        }

        // 3. If we get here the internal structure is not what we expect
        throw new IllegalStateException("Unable to locate the internal excluded‑fields map in WriteOptionsBuilder");
    }

    @Test
    public void testAddExcludedFields() throws Exception {
        // Prepare a map of excluded field names for TestClass
        Map<Class<?>, Collection<String>> excludedMap = new HashMap<>();
        excludedMap.put(TestClass.class, Arrays.asList("a", "b"));

        // Create a fresh builder and add the excluded fields
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addExcludedFields(excludedMap);

        // Obtain the internal map that stores excluded fields
        Map<Class<?>, Collection<String>> internalMap = getInternalExcludedMap(builder);

        // Verify that the map now contains an entry for TestClass
        assertNotNull("Internal excludedFields map should not be null", internalMap);
        assertTrue("Internal map should contain TestClass key", internalMap.containsKey(TestClass.class));

        // Verify that the stored collection matches the supplied field names
        Collection<String> storedFields = internalMap.get(TestClass.class);
        assertNotNull("Stored field collection should not be null", storedFields);
        assertEquals("Stored collection should contain exactly 2 elements", 2, storedFields.size());
        assertTrue("Stored collection should contain field 'a'", storedFields.contains("a"));
        assertTrue("Stored collection should contain field 'b'", storedFields.contains("b"));

        // Add another set of excluded fields for the same class and verify merging behavior
        Map<Class<?>, Collection<String>> secondMap = new HashMap<>();
        secondMap.put(TestClass.class, Collections.singletonList("c"));
        builder.addExcludedFields(secondMap);

        // Re‑read the internal map after the second addition
        Map<Class<?>, Collection<String>> mergedMap = getInternalExcludedMap(builder);
        Collection<String> mergedFields = mergedMap.get(TestClass.class);
        assertEquals("After merging, collection should contain 3 elements", 3, mergedFields.size());
        assertTrue("Merged collection should contain field 'c'", mergedFields.contains("c"));
    }
}
