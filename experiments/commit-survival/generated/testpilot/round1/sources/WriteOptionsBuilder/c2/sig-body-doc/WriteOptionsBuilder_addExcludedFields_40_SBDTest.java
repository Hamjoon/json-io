package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addExcludedFields_40_SBDTest {

    // Simple POJO used for the test
    public static class TestClass {
        public int a;
        public String b;
        public double c;
    }

    @Test
    public void testAddExcludedFields() throws Exception {
        // Prepare a map of excluded field names for TestClass
        Map<Class<?>, Collection<String>> excludedMap = new HashMap<>();
        excludedMap.put(TestClass.class, Arrays.asList("a", "b"));

        // Create a fresh builder and add the excluded fields
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addExcludedFields(excludedMap);

        // Use reflection to obtain the internal map that stores excluded fields
        Field internalMapField = WriteOptionsBuilder.class.getDeclaredField("excludedFields");
        internalMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Collection<String>> internalMap = (Map<Class<?>, Collection<String>>) internalMapField.get(builder);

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
        @SuppressWarnings("unchecked")
        Map<Class<?>, Collection<String>> mergedMap = (Map<Class<?>, Collection<String>>) internalMapField.get(builder);
        Collection<String> mergedFields = mergedMap.get(TestClass.class);
        assertEquals("After merging, collection should contain 3 elements", 3, mergedFields.size());
        assertTrue("Merged collection should contain field 'c'", mergedFields.contains("c"));
    }
}
