package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addIncludedFields_37_SDTest {

    @Test
    public void testAddIncludedFields() throws Exception {
        // Prepare a map of included fields
        Map<Class<?>, Collection<String>> includeMap = new HashMap<>();
        includeMap.put(SampleClass.class, Arrays.asList("fieldA", "fieldB"));

        // Create a builder and add the map
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addIncludedFields(includeMap);

        // Build the WriteOptions instance – the included fields are stored there
        WriteOptions options = builder.build();

        // Use reflection to obtain the private field that stores the included fields inside WriteOptions
        Field includedField = WriteOptions.class.getDeclaredField("includedFields");
        includedField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Collection<String>> internalMap =
                (Map<Class<?>, Collection<String>>) includedField.get(options);

        // Verify that the internal map is not null and contains the expected entry
        assertNotNull("Internal includedFields map should not be null", internalMap);
        assertTrue("Internal map should contain SampleClass key", internalMap.containsKey(SampleClass.class));

        Collection<String> storedFields = internalMap.get(SampleClass.class);
        assertNotNull("Stored field collection should not be null", storedFields);
        assertEquals("Stored field collection size should match", 2, storedFields.size());
        assertTrue("Stored fields should contain 'fieldA'", storedFields.contains("fieldA"));
        assertTrue("Stored fields should contain 'fieldB'", storedFields.contains("fieldB"));
    }

    // Simple POJO used only for the purpose of the test
    public static class SampleClass {
        public String fieldA;
        public String fieldB;
        public String fieldC;
    }
}
