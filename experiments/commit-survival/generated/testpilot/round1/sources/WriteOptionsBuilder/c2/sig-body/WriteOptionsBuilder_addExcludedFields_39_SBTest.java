package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addExcludedFields_39_SBTest {

    // Simple POJO used for testing
    public static class Sample {
        public int a;
        public int b;
        public int c;
    }

    @Test
    public void testAddExcludedFields() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // First addition of excluded fields
        Collection<String> firstFields = Arrays.asList("a", "b");
        builder.addExcludedFields(Sample.class, firstFields);

        // Access the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Access the private 'excludedFieldNames' map inside the options object
        Field mapField = options.getClass().getDeclaredField("excludedFieldNames");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> excludedMap = (Map<Class<?>, Set<String>>) mapField.get(options);

        // Verify that the map contains the class and the correct fields
        assertTrue("Map should contain the Sample class as a key", excludedMap.containsKey(Sample.class));
        Set<String> storedSet = excludedMap.get(Sample.class);
        assertEquals("Stored set should match the first collection of fields",
                new HashSet<>(firstFields), storedSet);

        // Second addition – ensure fields are accumulated, not replaced
        Collection<String> secondFields = Collections.singletonList("c");
        builder.addExcludedFields(Sample.class, secondFields);

        // The same map instance should now contain the additional field
        Set<String> updatedSet = excludedMap.get(Sample.class);
        Set<String> expectedSet = new HashSet<>(Arrays.asList("a", "b", "c"));
        assertEquals("After second call, set should contain all three fields", expectedSet, updatedSet);
    }
}
