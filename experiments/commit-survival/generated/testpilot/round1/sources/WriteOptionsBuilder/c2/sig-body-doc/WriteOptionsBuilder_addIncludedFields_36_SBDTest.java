package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collection;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addIncludedFields_36_SBDTest {

    // Simple class used for testing field inclusion
    private static class SampleClass {
        public String a;
        public int b;
        public double c;
    }

    @Test
    public void testAddIncludedFields() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        Collection<String> firstFields = Arrays.asList("a", "b");
        Collection<String> secondFields = Arrays.asList("c");

        // Act – first addition
        builder.addIncludedFields(SampleClass.class, firstFields);
        // Act – second addition (should merge with the first)
        builder.addIncludedFields(SampleClass.class, secondFields);

        // Use reflection to reach the private 'options' field inside WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, retrieve the 'includedFieldNames' map
        Field incMapField = options.getClass().getDeclaredField("includedFieldNames");
        incMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> incMap = (Map<Class<?>, Set<String>>) incMapField.get(options);

        // Assert that the map contains an entry for SampleClass
        assertTrue("includedFieldNames should contain the SampleClass key", incMap.containsKey(SampleClass.class));

        // Retrieve the set of field names for SampleClass
        Set<String> fieldSet = incMap.get(SampleClass.class);

        // Verify that all three fields are present and no others
        assertEquals("There should be exactly three included fields", 3, fieldSet.size());
        assertTrue("Field 'a' should be included", fieldSet.contains("a"));
        assertTrue("Field 'b' should be included", fieldSet.contains("b"));
        assertTrue("Field 'c' should be included", fieldSet.contains("c"));
    }
}
