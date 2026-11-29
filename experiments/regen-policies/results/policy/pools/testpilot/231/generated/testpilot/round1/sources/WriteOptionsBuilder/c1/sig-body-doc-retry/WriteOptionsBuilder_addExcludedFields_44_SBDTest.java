package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.containsInAnyOrder;

/**
 * Test that {@link WriteOptionsBuilder#addExcludedFields(Map)} correctly stores the supplied
 * mapping. The test does not rely on the exact name of the internal field – it discovers the
 * field that holds a {@code Map<Class<?>, Collection<String>>} via reflection.
 */
public class WriteOptionsBuilder_addExcludedFields_44_SBDTest {

    /** Simple POJO used only for the test – its fields are irrelevant, only the class token matters. */
    public static class Sample {
        public String field1;
        public int field2;
        private String hidden;
    }

    @Test
    public void testAddExcludedFields() throws Exception {
        // Arrange – create a builder and a map with one entry.
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        Map<Class<?>, Collection<String>> excludedMap = new HashMap<>();
        excludedMap.put(Sample.class, Arrays.asList("field1", "field2"));

        // Act – invoke the method under test.
        builder.addExcludedFields(excludedMap);

        // Build the WriteOptions instance – this is where the builder stores its configuration.
        WriteOptions options = builder.build();

        // Discover the internal map that holds the excluded fields.
        @SuppressWarnings("unchecked")
        Map<Class<?>, Collection<String>> internalMap = null;

        for (Field f : options.getClass().getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                Object candidate = f.get(options);
                if (candidate instanceof Map) {
                    Map<?, ?> map = (Map<?, ?>) candidate;
                    // Heuristic: the map should contain our Sample class as a key.
                    if (map.containsKey(Sample.class)) {
                        internalMap = (Map<Class<?>, Collection<String>>) map;
                        break;
                    }
                }
            }
        }

        assertNotNull("Could not locate the internal excluded‑fields map in WriteOptions", internalMap);
        assertTrue("Internal map should contain the Sample class as a key", internalMap.containsKey(Sample.class));

        Collection<String> internalCollection = internalMap.get(Sample.class);
        assertNotNull("Collection for Sample class should not be null", internalCollection);
        // The builder may store the collection as a Set; we only care that it contains the expected names.
        assertThat("Excluded field collection should contain both field names",
                internalCollection, containsInAnyOrder("field1", "field2"));
    }
}
