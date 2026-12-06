package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addIncludedFields_39_SDTest {

    // Simple POJO used for the test
    public static class Sample {
        public int a;
        public String b;
        private double c; // not to be included
    }

    @Test
    public void testAddIncludedFields() throws Exception {
        // Prepare the map of included field names
        Map<Class<?>, Collection<String>> includeMap = new HashMap<>();
        includeMap.put(Sample.class, Arrays.asList("a", "b"));

        // Create the builder and add the map
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addIncludedFields(includeMap);

        // Build the WriteOptions instance – this is where the data is actually stored
        WriteOptions options = builder.build();

        // Use reflection to obtain the private field that stores the included fields inside WriteOptions
        Field includedField = WriteOptions.class.getDeclaredField("includedFields");
        includedField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Collection<String>> internalMap =
                (Map<Class<?>, Collection<String>>) includedField.get(options);

        // Verify that the internal map was populated correctly
        assertNotNull("Internal includedFields map should not be null", internalMap);
        assertTrue("Internal map should contain the Sample class key", internalMap.containsKey(Sample.class));

        Collection<String> storedFields = internalMap.get(Sample.class);
        assertNotNull("Stored field collection should not be null", storedFields);
        // The builder should keep the exact collection we supplied (order does not matter)
        assertEquals("Stored field collection should match the supplied collection",
                new HashSet<>(Arrays.asList("a", "b")), new HashSet<>(storedFields));
    }
}
