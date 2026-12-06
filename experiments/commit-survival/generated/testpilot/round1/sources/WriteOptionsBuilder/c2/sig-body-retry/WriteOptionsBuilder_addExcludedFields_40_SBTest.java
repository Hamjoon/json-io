package com.cedarsoftware.io;

import org.junit.Test;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_addExcludedFields_40_SBTest {

    // Simple POJO used for the test
    public static class TestClass {
        public String a;
        public int b;
        private double c; // should not matter – we only care about name strings
    }

    @Test
    public void testAddExcludedFields() {
        // Prepare the map of excluded field names
        Map<Class<?>, Collection<String>> excludedMap = new HashMap<>();
        excludedMap.put(TestClass.class, Arrays.asList("a", "b"));

        // Create a fresh builder and add the excluded fields
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addExcludedFields(excludedMap);

        // Obtain the built WriteOptions and inspect its excluded‑fields map via the public API
        WriteOptions options = builder.build();
        Map<Class<?>, Set<String>> internalMap = options.getExcludedFields();

        // Verify that the map now contains an entry for TestClass
        assertNotNull("Internal excluded‑fields map should not be null", internalMap);
        assertTrue("Map should contain TestClass as a key", internalMap.containsKey(TestClass.class));

        // Verify that the stored collection contains exactly the two field names we added
        Set<String> storedNames = internalMap.get(TestClass.class);
        assertThat(storedNames, containsInAnyOrder("a", "b"));
    }
}
