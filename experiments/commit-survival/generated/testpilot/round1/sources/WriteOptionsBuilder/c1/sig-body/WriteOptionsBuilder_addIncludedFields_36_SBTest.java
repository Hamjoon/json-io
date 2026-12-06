package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addIncludedFields_36_SBTest {

    // Simple POJO used for the test
    public static class Sample {
        public int field1;
        public String field2;
        private double field3;
    }

    @Test
    public void testAddIncludedFields() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – add fields in two separate calls to verify merging behaviour
        builder.addIncludedFields(Sample.class, Arrays.asList("field1"));
        builder.addIncludedFields(Sample.class, Arrays.asList("field2"));

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, the map is called 'includedFieldNames'
        Field mapField = options.getClass().getDeclaredField("includedFieldNames");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> includedMap = (Map<Class<?>, Set<String>>) mapField.get(options);

        // Assert that the map contains an entry for Sample.class
        assertNotNull("includedFieldNames map should not be null", includedMap);
        Set<String> fields = includedMap.get(Sample.class);
        assertNotNull("Fields set for Sample.class should not be null", fields);

        // Verify that both field names are present and no extra entries exist
        assertEquals("Exactly two field names should be stored", 2, fields.size());
        assertTrue("field1 should be included", fields.contains("field1"));
        assertTrue("field2 should be included", fields.contains("field2"));
    }
}
