package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.lang.reflect.*;

public class WriteOptionsBuilder_addIncludedFields_38_SBDTest {

    // Simple sample class used for testing field inclusion
    public static class Sample {
        public int a;
        public String b;
        public double c;
    }

    @Test
    public void testAddIncludedFields() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // First addition of fields
        Collection<String> firstFields = Arrays.asList("a", "b");
        builder.addIncludedFields(Sample.class, firstFields);

        // Second addition (to test cumulative behavior)
        Collection<String> secondFields = Collections.singleton("c");
        builder.addIncludedFields(Sample.class, secondFields);

        try {
            // Access the private 'options' field inside WriteOptionsBuilder
            Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
            optionsField.setAccessible(true);
            Object options = optionsField.get(builder);

            // Access the private 'includedFieldNames' map inside WriteOptions
            Field mapField = options.getClass().getDeclaredField("includedFieldNames");
            mapField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<Class<?>, Set<String>> includedMap = (Map<Class<?>, Set<String>>) mapField.get(options);

            // Verify that the map contains an entry for Sample.class
            assertTrue("Map should contain Sample.class as a key", includedMap.containsKey(Sample.class));

            // Verify that the set of field names includes all three fields a, b, and c
            Set<String> expected = new HashSet<>(Arrays.asList("a", "b", "c"));
            Set<String> actual = includedMap.get(Sample.class);
            assertEquals("Included fields should match the expected set", expected, actual);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed while inspecting WriteOptionsBuilder internals: " + e);
        }
    }
}
