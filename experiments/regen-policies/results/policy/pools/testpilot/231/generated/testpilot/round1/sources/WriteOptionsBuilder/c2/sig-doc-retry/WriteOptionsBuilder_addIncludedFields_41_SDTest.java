package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addIncludedFields_41_SDTest {

    // Simple POJO used only for the purpose of the test
    private static class Sample {
        public String a;
        public int b;
        private double c; // should be ignored because it's private, but we only test name handling
    }

    @Test
    public void testAddIncludedFields() throws Exception {
        // ------------------------------------------------------------
        // 1. Prepare the map that will be passed to addIncludedFields(...)
        // ------------------------------------------------------------
        Map<Class<?>, Collection<String>> includeMap = new HashMap<>();
        includeMap.put(Sample.class, Arrays.asList("a", "b"));

        // ------------------------------------------------------------
        // 2. Create a fresh builder and invoke the method under test
        // ------------------------------------------------------------
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addIncludedFields(includeMap);

        // ------------------------------------------------------------
        // 3. Locate the internal map that stores the included‑field data.
        //    Instead of relying on a specific field name, we look for any
        //    Map field that, after the call, contains the Sample class as a key.
        // ------------------------------------------------------------
        Field internalMapField = null;
        Map<Class<?>, Collection<String>> internalMap = null;

        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                @SuppressWarnings("unchecked")
                Map<Class<?>, Collection<String>> candidate =
                        (Map<Class<?>, Collection<String>>) f.get(builder);
                if (candidate != null && candidate.containsKey(Sample.class)) {
                    internalMapField = f;
                    internalMap = candidate;
                    break;
                }
            }
        }

        assertNotNull("Could not locate the internal included‑fields map in WriteOptionsBuilder",
                internalMapField);
        assertNotNull("Internal included‑fields map should not be null after addIncludedFields",
                internalMap);

        // ------------------------------------------------------------
        // 4. Verify that the map now contains the entry we added.
        // ------------------------------------------------------------
        assertTrue("Internal map should contain the Sample class as a key",
                internalMap.containsKey(Sample.class));

        Collection<String> storedNames = internalMap.get(Sample.class);
        assertNotNull("Stored collection for Sample should not be null", storedNames);

        // The builder may store the collection as a mutable copy; we only care about content.
        assertEquals("Stored collection should contain exactly the two field names we supplied",
                new HashSet<>(Arrays.asList("a", "b")),
                new HashSet<>(storedNames));
    }
}
