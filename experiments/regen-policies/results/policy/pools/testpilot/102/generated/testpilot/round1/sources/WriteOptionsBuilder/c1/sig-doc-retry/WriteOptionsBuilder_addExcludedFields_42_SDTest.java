package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link WriteOptionsBuilder#addExcludedFields(java.util.Map)}.
 */
public class WriteOptionsBuilder_addExcludedFields_42_SDTest {

    /** Simple POJO used for the test. */
    public static class SampleClass {
        public String a;
        public int b;
        public double c;
    }

    @Test
    public void testAddExcludedFields() throws Exception {
        // Arrange – create a builder and a map of excluded field names
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        Map<Class<?>, Collection<String>> excludedMap = new HashMap<>();
        excludedMap.put(SampleClass.class, Arrays.asList("a", "b"));

        // Act – add the excluded fields to the builder
        builder.addExcludedFields(excludedMap);

        // Assert – use reflection to locate the internal map that stores excluded fields.
        // The exact field name may vary between library versions, so we locate the first
        // field of type Map<Class<?>, Collection<String>>.
        Field excludedField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                // Heuristic: check generic type via name (best‑effort, not guaranteed)
                // Accept the first Map field we encounter.
                excludedField = f;
                break;
            }
        }

        assertNotNull("Could not locate the internal excluded fields map via reflection", excludedField);
        excludedField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<Class<?>, Collection<String>> internalMap =
                (Map<Class<?>, Collection<String>>) excludedField.get(builder);

        assertNotNull("The internal excludedFields map should not be null", internalMap);
        assertTrue("The map should contain an entry for SampleClass",
                internalMap.containsKey(SampleClass.class));

        Collection<String> actualFields = internalMap.get(SampleClass.class);
        assertThat("The excluded field collection should contain the expected names",
                actualFields, Matchers.containsInAnyOrder("a", "b"));
    }
}
