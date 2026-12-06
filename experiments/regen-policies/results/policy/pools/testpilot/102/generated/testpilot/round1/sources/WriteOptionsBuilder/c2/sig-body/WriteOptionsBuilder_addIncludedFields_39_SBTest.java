package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addIncludedFields_39_SBTest {

    @Test
    public void testAddIncludedFields() throws Exception {
        // Prepare a map of classes to field names
        Map<Class<?>, Collection<String>> includeMap = new HashMap<>();
        includeMap.put(String.class, Arrays.asList("value", "hash"));
        includeMap.put(Integer.class, Collections.singleton("value"));

        // Create the builder and invoke the method under test
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addIncludedFields(includeMap);

        // Build the WriteOptions instance (the builder returns a WriteOptions object)
        // The concrete type is WriteOptions, but we only need reflection to inspect it.
        Object writeOptions = builder.build();

        // Access the private 'includedFields' map inside WriteOptions
        Field includedField = writeOptions.getClass().getDeclaredField("includedFields");
        includedField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Collection<String>> actualIncluded =
                (Map<Class<?>, Collection<String>>) includedField.get(writeOptions);

        // Verify that the map contains the expected entries
        assertNotNull("includedFields map should not be null", actualIncluded);
        assertEquals("Map should contain exactly 2 entries", 2, actualIncluded.size());

        // Verify String.class entry
        Collection<String> stringFields = actualIncluded.get(String.class);
        assertNotNull("String entry should be present", stringFields);
        assertTrue("String fields should contain 'value'", stringFields.contains("value"));
        assertTrue("String fields should contain 'hash'", stringFields.contains("hash"));

        // Verify Integer.class entry
        Collection<String> intFields = actualIncluded.get(Integer.class);
        assertNotNull("Integer entry should be present", intFields);
        assertEquals("Integer should have exactly one field", 1, intFields.size());
        assertTrue("Integer fields should contain 'value'", intFields.contains("value"));
    }
}
