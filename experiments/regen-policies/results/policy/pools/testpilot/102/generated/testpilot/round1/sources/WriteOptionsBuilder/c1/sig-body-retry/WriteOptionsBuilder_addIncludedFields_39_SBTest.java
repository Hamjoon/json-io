package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addIncludedFields_39_SBTest {

    // Simple POJO used for the test
    public static class SampleClass {
        public int a;
        public String b;
        public double c;
    }

    @Test
    public void testAddIncludedFields() throws Exception {
        // First map – include fields "a" and "b"
        Map<Class<?>, Collection<String>> first = new HashMap<>();
        first.put(SampleClass.class, Arrays.asList("a", "b"));

        // Second map – include field "c" for the same class
        Map<Class<?>, Collection<String>> second = new HashMap<>();
        second.put(SampleClass.class, Collections.singleton("c"));

        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Add the first set of fields
        builder.addIncludedFields(first);
        // Add the second set of fields (should merge with the first)
        builder.addIncludedFields(second);

        // -----------------------------------------------------------------
        // The internal map that stores the included fields is private.
        // In different versions of json‑io the field name changed from
        // "includedFieldNames" to "includedFields".  The test now tries both
        // names via reflection, falling back to the one that exists.
        // -----------------------------------------------------------------
        Field includedMapField;
        try {
            includedMapField = WriteOptionsBuilder.class.getDeclaredField("includedFieldNames");
        } catch (NoSuchFieldException e) {
            // older / newer versions use a different name
            includedMapField = WriteOptionsBuilder.class.getDeclaredField("includedFields");
        }
        includedMapField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<Class<?>, Collection<String>> internalMap =
                (Map<Class<?>, Collection<String>>) includedMapField.get(builder);

        // Verify that the map contains exactly one entry for SampleClass
        assertEquals("There should be exactly one class entry", 1, internalMap.size());
        assertTrue("Map should contain SampleClass key", internalMap.containsKey(SampleClass.class));

        // Verify that the collection for SampleClass contains all three field names
        Collection<String> fields = internalMap.get(SampleClass.class);
        assertNotNull("Field collection should not be null", fields);
        assertEquals("Field collection should contain three entries", 3, fields.size());
        assertTrue("Field collection should contain 'a'", fields.contains("a"));
        assertTrue("Field collection should contain 'b'", fields.contains("b"));
        assertTrue("Field collection should contain 'c'", fields.contains("c"));
    }
}
