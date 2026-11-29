package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addIncludedField_39_SBTest {

    // Simple class used for testing field inclusion
    public static class Sample {
        public int a;
        private String b;
    }

    @Test
    public void testAddIncludedField() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act
        builder.addIncludedField(Sample.class, "a");

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The WriteOptions class holds a map called 'includedFieldNames'
        Field includedMapField = options.getClass().getDeclaredField("includedFieldNames");
        includedMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> includedMap = (Map<Class<?>, Set<String>>) includedMapField.get(options);

        // Assert that the map contains the expected entry
        assertNotNull("includedFieldNames map should not be null", includedMap);
        assertTrue("Map should contain the Sample class as a key", includedMap.containsKey(Sample.class));

        Set<String> fields = includedMap.get(Sample.class);
        assertNotNull("Field set for Sample class should not be null", fields);
        assertEquals("Field set should contain exactly one entry", 1, fields.size());
        assertTrue("Field set should contain the field name 'a'", fields.contains("a"));
    }
}
