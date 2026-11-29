package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addExcludedFields_41_SDTest {

    // Simple POJO used only for the purpose of the test
    private static class Dummy {
        public String a;
        public int b;
        public boolean c;
    }

    @Test
    public void testAddExcludedFields() throws Exception {
        // Arrange – create a builder and a collection of fields to exclude
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Collection<String> firstBatch = Arrays.asList("a", "b");
        Collection<String> secondBatch = Collections.singletonList("c");

        // Act – add the first batch, then add a second batch for the same class
        builder.addExcludedFields(Dummy.class, firstBatch);
        builder.addExcludedFields(Dummy.class, secondBatch);

        // Build the WriteOptions instance – the excluded fields are stored there
        WriteOptions options = builder.build();

        // Use reflection to obtain the internal map that stores excluded fields
        // The map lives inside WriteOptions (named "excludedFields")
        Field mapField = WriteOptions.class.getDeclaredField("excludedFields");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> excludedMap = (Map<Class<?>, Set<String>>) mapField.get(options);

        // Assert – the map must contain an entry for Dummy.class
        assertNotNull("Excluded fields map should not be null", excludedMap);
        assertTrue("Map should contain Dummy.class as a key", excludedMap.containsKey(Dummy.class));

        // The associated set must contain all three field names, no duplicates
        Set<String> excludedSet = excludedMap.get(Dummy.class);
        assertNotNull("Excluded set for Dummy.class should not be null", excludedSet);
        assertEquals("Excluded set should contain exactly three entries", 3, excludedSet.size());
        assertTrue("Set should contain field 'a'", excludedSet.contains("a"));
        assertTrue("Set should contain field 'b'", excludedSet.contains("b"));
        assertTrue("Set should contain field 'c'", excludedSet.contains("c"));
    }
}
