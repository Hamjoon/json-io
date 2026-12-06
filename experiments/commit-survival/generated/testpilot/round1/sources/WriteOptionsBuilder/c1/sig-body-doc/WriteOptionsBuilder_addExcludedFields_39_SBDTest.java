package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_addExcludedFields_39_SBDTest {

    // Simple POJO used for the test
    public static class TestClass {
        public String a;
        public int b;
        public double c;
    }

    @Test
    public void testAddExcludedFields() throws Exception {
        // Prepare a collection of field names to exclude
        Collection<String> firstBatch = Arrays.asList("a", "b");
        Collection<String> secondBatch = Collections.singletonList("c");

        // Build the options, adding the first batch of excluded fields
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addExcludedFields(TestClass.class, firstBatch);
        // Add a second batch to verify that the method merges with existing entries
        builder.addExcludedFields(TestClass.class, secondBatch);

        // Build the final WriteOptions instance
        Object writeOptions = builder.build(); // the concrete type is WriteOptions, but we keep it generic

        // Use reflection to access the private 'excludedFieldNames' map inside WriteOptions
        Field excludedMapField = writeOptions.getClass().getDeclaredField("excludedFieldNames");
        excludedMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> excludedMap = (Map<Class<?>, Set<String>>) excludedMapField.get(writeOptions);

        // Verify that the map contains an entry for TestClass
        assertTrue("Map should contain the TestClass key", excludedMap.containsKey(TestClass.class));

        // Verify that all three fields are present in the set (order is not important)
        Set<String> excludedFields = excludedMap.get(TestClass.class);
        assertThat("Excluded fields for TestClass should contain a, b, c",
                excludedFields, containsInAnyOrder("a", "b", "c"));
    }
}
