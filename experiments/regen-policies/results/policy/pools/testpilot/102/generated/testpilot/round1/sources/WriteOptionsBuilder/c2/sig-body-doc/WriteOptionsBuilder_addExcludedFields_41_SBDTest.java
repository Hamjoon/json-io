package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addExcludedFields_41_SBDTest {

    // Simple class used for the test – the actual fields are irrelevant,
    // we only need a distinct Class object.
    private static class Sample {
        public int foo;
        public String bar;
    }

    @Test
    public void testAddExcludedFields() throws Exception {
        // Arrange – create a builder and a collection of field names to exclude
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addExcludedFields(Sample.class, Arrays.asList("foo", "nonExistent"));

        // Act – build the WriteOptions instance that holds the configuration
        Object writeOptions = builder.build(); // the concrete type is WriteOptions (package‑private)

        // Use reflection to obtain the internal map: Map<Class<?>, Set<String>> excludedFieldNames
        Field mapField = writeOptions.getClass().getDeclaredField("excludedFieldNames");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> excludedMap = (Map<Class<?>, Set<String>>) mapField.get(writeOptions);

        // Assert – the map contains an entry for Sample.class
        assertNotNull("The excludedFieldNames map should not be null", excludedMap);
        assertTrue("The map should contain the Sample class as a key", excludedMap.containsKey(Sample.class));

        // The associated set must contain exactly the two field names we added
        Set<String> excludedSet = excludedMap.get(Sample.class);
        assertNotNull("The set of excluded fields for Sample should not be null", excludedSet);
        assertEquals("The set should contain exactly two entries", 2, excludedSet.size());
        assertTrue("The set should contain 'foo'", excludedSet.contains("foo"));
        assertTrue("The set should contain 'nonExistent'", excludedSet.contains("nonExistent"));
    }
}
