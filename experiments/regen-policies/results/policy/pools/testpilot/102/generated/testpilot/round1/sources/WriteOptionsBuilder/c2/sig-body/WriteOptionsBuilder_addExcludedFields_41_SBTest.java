package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addExcludedFields_41_SBTest {

    // Simple POJO used for the test
    private static class SampleClass {
        public int a;
        public String b;
        public double c;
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

        // Use reflection to reach the private 'options' field inside WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, reach the private 'excludedFieldNames' map
        Field excludedMapField = options.getClass().getDeclaredField("excludedFieldNames");
        excludedMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> excludedMap = (Map<Class<?>, Set<String>>) excludedMapField.get(options);

        // Assert that the map contains an entry for SampleClass
        assertTrue("Map should contain SampleClass key", excludedMap.containsKey(SampleClass.class));

        // Retrieve the set of excluded field names for SampleClass
        Set<String> excludedFields = excludedMap.get(SampleClass.class);

        // Verify that all three fields are present and no extra fields exist
        Set<String> expected = new LinkedHashSet<>(Arrays.asList("a", "b", "c"));
        assertEquals("Excluded fields set should contain exactly the added field names", expected, excludedFields);
    }
}
