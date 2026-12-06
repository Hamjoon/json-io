package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collection;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addIncludedFields_38_SBDTest {

    // Simple POJO used for the test
    private static class Sample {
        public int a;
        public String b;
    }

    @Test
    public void testAddIncludedFields() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Collection<String> firstFields = Arrays.asList("a", "b");
        Collection<String> secondFields = Arrays.asList("c");

        // Act – first addition
        builder.addIncludedFields(Sample.class, firstFields);
        // Act – second addition (to verify merging behaviour)
        builder.addIncludedFields(Sample.class, secondFields);

        // Use reflection to reach the private 'options' field inside WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, retrieve the 'includedFieldNames' map
        Field mapField = options.getClass().getDeclaredField("includedFieldNames");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> includedMap = (Map<Class<?>, Set<String>>) mapField.get(options);

        // Assert that the map contains an entry for Sample.class
        assertTrue("Map should contain the Sample class as a key", includedMap.containsKey(Sample.class));

        // Retrieve the set of field names stored for Sample.class
        Set<String> storedFields = includedMap.get(Sample.class);

        // Verify that all fields from both calls are present
        assertEquals("There should be three included field names", 3, storedFields.size());
        assertTrue("Field 'a' should be included", storedFields.contains("a"));
        assertTrue("Field 'b' should be included", storedFields.contains("b"));
        assertTrue("Field 'c' should be included", storedFields.contains("c"));
    }
}
