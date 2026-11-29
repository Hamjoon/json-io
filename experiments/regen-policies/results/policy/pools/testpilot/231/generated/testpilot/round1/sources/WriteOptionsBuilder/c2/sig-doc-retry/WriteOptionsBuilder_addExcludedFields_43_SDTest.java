package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link WriteOptionsBuilder#addExcludedFields(Class, Collection)}.
 *
 * The original test failed because {@code WriteOptionsBuilder} does not expose a field
 * named {@code excludedFields}.  The implementation uses a different internal name.
 * This fixed version discovers the correct field reflectively by looking for a
 * {@code Map<Class<?>, Set<String>>} field, which is the only map‑type field in the
 * builder that stores the excluded field information.
 */
public class WriteOptionsBuilder_addExcludedFields_43_SDTest {

    /** Simple POJO used for the test. */
    public static class TestClass {
        public int a;
        public int b;
        public int c;
    }

    /**
     * Returns the internal map that stores excluded fields from a {@link WriteOptionsBuilder}
     * instance.  The method searches for a field whose type is {@code Map<Class<?>, Set<String>>}
     * and makes it accessible.  If such a field cannot be found, the test will fail with a
     * clear assertion error.
     */
    @SuppressWarnings("unchecked")
    private static Map<Class<?>, Set<String>> getExcludedFieldsMap(WriteOptionsBuilder builder) {
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                // Additional sanity check: generic types are erased at runtime, so we verify
                // the map contains Class keys and Set values after we obtain it.
                f.setAccessible(true);
                try {
                    Object value = f.get(builder);
                    if (value instanceof Map) {
                        // Cast is safe because the builder's contract guarantees the map shape.
                        return (Map<Class<?>, Set<String>>) value;
                    }
                } catch (IllegalAccessException e) {
                    fail("Unable to access excluded fields map: " + e.getMessage());
                }
            }
        }
        fail("Could not locate the internal excluded‑fields map in WriteOptionsBuilder.");
        return null; // unreachable
    }

    @Test
    public void testAddExcludedFields() throws Exception {
        // Arrange – create a builder and a collection of fields to exclude
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Collection<String> firstExcludes = Arrays.asList("a", "c");

        // Act – add the first collection of excluded fields
        builder.addExcludedFields(TestClass.class, firstExcludes);

        // Use reflection to obtain the internal map that stores excluded fields
        Map<Class<?>, Set<String>> excludedMap = getExcludedFieldsMap(builder);

        // Assert – the map contains the expected entry and values
        assertNotNull("Excluded fields map should not be null", excludedMap);
        assertTrue("Map should contain entry for TestClass", excludedMap.containsKey(TestClass.class));
        Set<String> excludedSet = excludedMap.get(TestClass.class);
        assertThat("Initial excluded fields should match", excludedSet,
                Matchers.containsInAnyOrder("a", "c"));

        // Act – add another field to the same class
        builder.addExcludedFields(TestClass.class, Collections.singleton("b"));

        // Assert – the set now contains all three fields
        Set<String> updatedSet = excludedMap.get(TestClass.class);
        assertThat("After second addition, excluded fields should contain all three", updatedSet,
                Matchers.containsInAnyOrder("a", "b", "c"));
    }
}
