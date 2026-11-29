package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link WriteOptionsBuilder#addExcludedFields(Map)}.
 */
public class WriteOptionsBuilder_addExcludedFields_42_STest {

    // Simple POJO used for the test
    private static class TestClass {
        public String a;
        public int b;
        private double c; // should be ignored because it's private, but we only care about name strings
    }

    @Test
    public void testAddExcludedFields() {
        // Prepare a map of excluded field names for TestClass
        Map<Class<?>, Collection<String>> excludedMap = new HashMap<>();
        excludedMap.put(TestClass.class, Arrays.asList("a", "b"));

        // Build options using the builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addExcludedFields(excludedMap);
        WriteOptions options = builder.build();

        // Verify that the excluded fields are stored correctly in the resulting WriteOptions
        Map<Class<?>, Collection<String>> resultMap = options.getExcludedFields();
        assertNotNull("Excluded fields map should not be null", resultMap);
        assertTrue("Result map should contain entry for TestClass", resultMap.containsKey(TestClass.class));

        Collection<String> excludedNames = resultMap.get(TestClass.class);
        assertNotNull("Excluded field collection for TestClass should not be null", excludedNames);
        // The builder should preserve the exact field names we supplied
        assertThat("Excluded field names should match the supplied collection",
                excludedNames, Matchers.containsInAnyOrder("a", "b"));

        // Adding another set of exclusions should merge with the existing ones
        Map<Class<?>, Collection<String>> secondMap = new HashMap<>();
        secondMap.put(TestClass.class, Arrays.asList("c"));
        builder.addExcludedFields(secondMap);
        WriteOptions mergedOptions = builder.build();
        Collection<String> mergedNames = mergedOptions.getExcludedFields().get(TestClass.class);
        assertThat("Merged excluded field names should contain all three entries",
                mergedNames, Matchers.containsInAnyOrder("a", "b", "c"));
    }
}
