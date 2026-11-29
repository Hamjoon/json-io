package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addIncludedFields_40_SBDTest {

    @Test
    public void testAddIncludedFields() throws Exception {
        // Sample class whose fields we will include
        class Sample {
            public int a;
            private String b;
        }

        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // First call – add field "a"
        builder.addIncludedFields(Sample.class, Collections.singletonList("a"));

        // Second call – add field "b" (should be merged with the previous call)
        builder.addIncludedFields(Sample.class, Collections.singletonList("b"));

        // Build the WriteOptions instance
        WriteOptions options = builder.build();

        // Retrieve the internal map of included field names.
        // Prefer a public accessor if it exists; otherwise fall back to reflection.
        Map<Class<?>, Set<String>> includedMap;
        try {
            Method accessor = options.getClass().getMethod("getIncludedFieldNames");
            //noinspection unchecked
            includedMap = (Map<Class<?>, Set<String>>) accessor.invoke(options);
        } catch (NoSuchMethodException nsme) {
            Field field = options.getClass().getDeclaredField("includedFieldNames");
            field.setAccessible(true);
            //noinspection unchecked
            includedMap = (Map<Class<?>, Set<String>>) field.get(options);
        }

        // Verify that the map is not null and contains an entry for Sample.class
        assertNotNull("The included‑field map must not be null", includedMap);
        assertTrue("The map should contain the Sample class as a key", includedMap.containsKey(Sample.class));

        // Verify that both field names are present for Sample.class
        Set<String> actualFields = includedMap.get(Sample.class);
        assertNotNull("The set of included fields for Sample must not be null", actualFields);
        Set<String> expectedFields = new HashSet<>(Arrays.asList("a", "b"));
        assertEquals("The included fields should match the ones added via the builder", expectedFields, actualFields);
    }
}
