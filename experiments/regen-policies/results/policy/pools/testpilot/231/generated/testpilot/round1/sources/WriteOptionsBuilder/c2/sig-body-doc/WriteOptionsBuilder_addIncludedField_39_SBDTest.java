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
public class WriteOptionsBuilder_addIncludedField_39_SBDTest {

    // Simple class used for testing field inclusion
    static class TestClass {
        public String field1;
        public String field2;
    }

    @Test
    public void testAddIncludedField() throws Exception {
        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Add a first field name
        builder.addIncludedField(TestClass.class, "field1");

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, retrieve the 'includedFieldNames' map
        Field incMapField = options.getClass().getDeclaredField("includedFieldNames");
        incMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> incMap = (Map<Class<?>, Set<String>>) incMapField.get(options);

        // Verify that the map now contains the entry for TestClass with the correct field
        assertTrue("Map should contain TestClass as a key", incMap.containsKey(TestClass.class));
        Set<String> fields = incMap.get(TestClass.class);
        assertNotNull("Field set for TestClass should not be null", fields);
        assertEquals("Field set should contain exactly one entry", 1, fields.size());
        assertTrue("Field set should contain 'field1'", fields.contains("field1"));

        // Add a second field name for the same class
        builder.addIncludedField(TestClass.class, "field2");

        // Re‑read the map (the same instance is mutated, but we read again for clarity)
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> incMapAfter = (Map<Class<?>, Set<String>>) incMapField.get(options);
        Set<String> fieldsAfter = incMapAfter.get(TestClass.class);
        assertEquals("Field set should now contain two entries", 2, fieldsAfter.size());
        assertTrue("Field set should contain 'field2'", fieldsAfter.contains("field2"));
        assertTrue("Field set should still contain 'field1'", fieldsAfter.contains("field1"));

        // Verify that a null field name results in an IllegalArgumentException
        try {
            builder.addIncludedField(TestClass.class, null);
            fail("Expected IllegalArgumentException when adding a null field name");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
