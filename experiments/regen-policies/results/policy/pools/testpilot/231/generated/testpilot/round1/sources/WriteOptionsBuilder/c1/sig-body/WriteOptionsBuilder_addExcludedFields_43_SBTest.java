package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addExcludedFields_43_SBTest {

    // Simple class used only for testing the exclusion map
    private static class SampleClass {
        public int a;
        public String b;
        public double c;
    }

    @Test
    public void testAddExcludedFields() throws Exception {
        // Arrange – create a builder and a collection of field names to exclude
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Collection<String> firstBatch = Arrays.asList("a", "b");

        // Act – add the first batch of excluded fields
        builder.addExcludedFields(SampleClass.class, firstBatch);

        // Use reflection to obtain the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, obtain the 'excludedFieldNames' map
        Field mapField = options.getClass().getDeclaredField("excludedFieldNames");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> excludedMap = (Map<Class<?>, Set<String>>) mapField.get(options);

        // Assert – the map contains the class key and the correct field names
        assertTrue("Map should contain the SampleClass key", excludedMap.containsKey(SampleClass.class));
        Set<String> excludedSet = excludedMap.get(SampleClass.class);
        assertEquals("Exactly two fields should be excluded after first call", 2, excludedSet.size());
        assertTrue("Field 'a' should be excluded", excludedSet.contains("a"));
        assertTrue("Field 'b' should be excluded", excludedSet.contains("b"));

        // Act – add another field to the same class
        builder.addExcludedFields(SampleClass.class, Collections.singleton("c"));

        // Re‑fetch the map (the same instance is still referenced, but we read it again for clarity)
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> updatedMap = (Map<Class<?>, Set<String>>) mapField.get(options);
        Set<String> updatedSet = updatedMap.get(SampleClass.class);

        // Assert – the new field is added while the previous ones remain
        assertEquals("Three fields should be excluded after second call", 3, updatedSet.size());
        assertTrue("Field 'c' should now be excluded", updatedSet.contains("c"));
        assertTrue("Field 'a' should still be excluded", updatedSet.contains("a"));
        assertTrue("Field 'b' should still be excluded", updatedSet.contains("b"));
    }
}
