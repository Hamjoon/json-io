package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addExcludedFields_39_SBTest {

    // Simple class used for testing field exclusion
    private static class SampleClass {
        public int a;
        public String b;
        private double c;
    }

    @Test
    public void testAddExcludedFields() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Collection<String> firstBatch = Arrays.asList("a", "b");
        Collection<String> secondBatch = Collections.singletonList("c");

        // Act – first addition
        builder.addExcludedFields(SampleClass.class, firstBatch);
        // Act – second addition (should merge with the first)
        builder.addExcludedFields(SampleClass.class, secondBatch);

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, retrieve the 'excludedFieldNames' map
        Field excludedMapField = options.getClass().getDeclaredField("excludedFieldNames");
        excludedMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> excludedMap = (Map<Class<?>, Set<String>>) excludedMapField.get(options);

        // Assert that the map contains an entry for SampleClass
        assertTrue("Map should contain SampleClass as a key", excludedMap.containsKey(SampleClass.class));

        // Retrieve the set of excluded field names for SampleClass
        Set<String> excludedFields = excludedMap.get(SampleClass.class);

        // Verify that all three fields are present and no extra fields were added
        Set<String> expected = new LinkedHashSet<>(Arrays.asList("a", "b", "c"));
        assertEquals("Excluded fields should match the combined collections", expected, excludedFields);
    }
}
