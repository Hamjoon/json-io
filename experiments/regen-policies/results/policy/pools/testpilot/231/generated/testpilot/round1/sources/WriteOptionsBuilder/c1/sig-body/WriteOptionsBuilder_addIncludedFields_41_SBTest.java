package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addIncludedFields_41_SBTest {

    // Simple POJO used for the test
    public static class SampleClass {
        public int field1;
        private String field2;
    }

    @Test
    public void testAddIncludedFields() throws Exception {
        // Prepare the map that will be passed to addIncludedFields
        Map<Class<?>, Collection<String>> input = new HashMap<>();
        input.put(SampleClass.class, Arrays.asList("field1", "field2"));

        // Create a fresh builder and invoke the method under test
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addIncludedFields(input);

        // Use reflection to obtain the private field that stores the included field names
        Field includedField = WriteOptionsBuilder.class.getDeclaredField("includedFieldNames");
        includedField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Collection<String>> internalMap = (Map<Class<?>, Collection<String>>) includedField.get(builder);

        // Verify that the internal map now contains the entry we added
        assertNotNull("Internal includedFieldNames map should not be null", internalMap);
        assertTrue("Internal map should contain SampleClass key", internalMap.containsKey(SampleClass.class));

        Collection<String> storedFields = internalMap.get(SampleClass.class);
        assertNotNull("Stored field collection should not be null", storedFields);
        // The builder may store the fields in a Set, so we just check for presence of both names
        assertTrue("Stored fields should contain 'field1'", storedFields.contains("field1"));
        assertTrue("Stored fields should contain 'field2'", storedFields.contains("field2"));
        // Ensure no extra fields were added
        assertEquals("Exactly two fields should be stored", 2, storedFields.size());
    }
}
