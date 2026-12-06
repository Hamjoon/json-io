package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addIncludedFields_36_SBDTest {

    // Simple POJO used for testing
    public static class Sample {
        public String a;
        public int b;
        public boolean c;
    }

    @Test
    public void testAddIncludedFields() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // First addition of fields "a" and "b"
        builder.addIncludedFields(Sample.class, Arrays.asList("a", "b"));

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside options, retrieve the 'includedFieldNames' map
        Field incMapField = options.getClass().getDeclaredField("includedFieldNames");
        incMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> incMap = (Map<Class<?>, Set<String>>) incMapField.get(options);

        // Verify that the map contains the Sample class with the correct fields
        assertTrue("Map should contain Sample class key", incMap.containsKey(Sample.class));
        Set<String> fields = incMap.get(Sample.class);
        assertEquals("Should contain exactly 2 fields after first addition", 2, fields.size());
        assertTrue(fields.containsAll(Arrays.asList("a", "b")));

        // Add another field "c" and ensure it merges with the existing set
        builder.addIncludedFields(Sample.class, Collections.singleton("c"));

        // Re‑fetch the map (the same instance is mutated, but we read again for clarity)
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> incMapAfter = (Map<Class<?>, Set<String>>) incMapField.get(options);
        Set<String> fieldsAfter = incMapAfter.get(Sample.class);
        assertEquals("Should contain exactly 3 fields after second addition", 3, fieldsAfter.size());
        assertTrue(fieldsAfter.containsAll(Arrays.asList("a", "b", "c")));
    }
}
