package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collection;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link WriteOptionsBuilder#addExcludedFields(Class, Collection)}.
 */
public class WriteOptionsBuilder_addExcludedFields_39_STest {

    /** Simple class used for testing excluded field handling. */
    public static class Sample {
        public int a;
        private String b;
    }

    @Test
    public void testAddExcludedFields() throws Exception {
        // Arrange: create a builder and a collection of field names to exclude
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Collection<String> excluded = Arrays.asList("a", "b");

        // Act: add the excluded fields for Sample.class and build the options
        builder.addExcludedFields(Sample.class, excluded);
        WriteOptions options = builder.build();

        // --------------------------------------------------------------------
        // Retrieve the internal map that holds the excluded fields.
        // The implementation may expose it via a public accessor or keep it
        // in a private field.  We first try a public getter; if that fails we
        // fall back to reflection on the expected private field name.
        // --------------------------------------------------------------------
        Map<Class<?>, Set<String>> excludedMap = null;

        // 1) Try a public getter (e.g., getExcludedFields())
        try {
            Method getter = options.getClass().getMethod("getExcludedFields");
            @SuppressWarnings("unchecked")
            Map<Class<?>, Set<String>> map = (Map<Class<?>, Set<String>>) getter.invoke(options);
            excludedMap = map;
        } catch (NoSuchMethodException ignored) {
            // No public getter – continue to reflection on the field.
        }

        // 2) If no getter, look for a private field (common names used in the library)
        if (excludedMap == null) {
            String[] possibleFieldNames = {"excludedFields", "excludedFieldsMap", "fieldExclusions"};
            NoSuchFieldException fieldException = null;
            for (String fieldName : possibleFieldNames) {
                try {
                    Field mapField = options.getClass().getDeclaredField(fieldName);
                    mapField.setAccessible(true);
                    @SuppressWarnings("unchecked")
                    Map<Class<?>, Set<String>> map = (Map<Class<?>, Set<String>>) mapField.get(options);
                    excludedMap = map;
                    break; // success
                } catch (NoSuchFieldException e) {
                    fieldException = e; // remember the last exception
                }
            }
            if (excludedMap == null) {
                // If we still haven't found it, re‑throw the last exception for a clear test failure.
                throw fieldException;
            }
        }

        // --------------------------------------------------------------------
        // Assertions – the map must contain the Sample class key and the exact
        // set of excluded field names that we supplied.
        // --------------------------------------------------------------------
        assertTrue("Excluded map should contain the Sample class key", excludedMap.containsKey(Sample.class));
        Set<String> actualSet = excludedMap.get(Sample.class);
        assertThat("Excluded fields for Sample should match the supplied collection",
                actualSet, Matchers.containsInAnyOrder("a", "b"));
    }
}
