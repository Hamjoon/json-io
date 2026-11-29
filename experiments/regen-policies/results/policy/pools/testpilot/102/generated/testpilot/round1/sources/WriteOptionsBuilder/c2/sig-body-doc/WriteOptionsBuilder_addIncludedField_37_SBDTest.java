package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link WriteOptionsBuilder#addIncludedField(Class, String)}.
 */
public class WriteOptionsBuilder_addIncludedField_37_SBDTest {

    // Simple POJO used for the test
    public static class Sample {
        public int a;
        private String b;
    }

    @Test
    public void testAddIncludedField() throws Exception {
        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Add a first field to be included
        builder.addIncludedField(Sample.class, "a");

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, retrieve the map that stores included field names
        Field incMapField = options.getClass().getDeclaredField("includedFieldNames");
        incMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> incMap = (Map<Class<?>, Set<String>>) incMapField.get(options);

        // Verify that the map now contains the Sample class with the field "a"
        assertTrue("Map should contain Sample class", incMap.containsKey(Sample.class));
        Set<String> fields = incMap.get(Sample.class);
        assertNotNull("Field set for Sample should not be null", fields);
        assertTrue("Field set should contain 'a'", fields.contains("a"));
        assertEquals("Only one field should be present after first addition", 1, fields.size());

        // Add a second field for the same class and verify the set grows
        builder.addIncludedField(Sample.class, "b");
        // Re‑read the map (the same instance is mutated, but we read again for clarity)
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> incMapAfterSecond = (Map<Class<?>, Set<String>>) incMapField.get(options);
        Set<String> fieldsAfterSecond = incMapAfterSecond.get(Sample.class);
        assertEquals("Two fields should be present after second addition", 2, fieldsAfterSecond.size());
        assertTrue("Field set should contain 'b'", fieldsAfterSecond.contains("b"));
        assertTrue("Field set should still contain 'a'", fieldsAfterSecond.contains("a"));

        // Verify that a null field name results in an IllegalArgumentException (as per Convention.throwIfNull)
        try {
            builder.addIncludedField(Sample.class, null);
            fail("Expected IllegalArgumentException when adding a null field name");
        } catch (IllegalArgumentException | NullPointerException e) {
            // Expected – the exact type depends on the implementation of Convention.throwIfNull
            assertTrue(e.getMessage().contains("includedFieldName cannot be null"));
        }
    }
}
