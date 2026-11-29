package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collection;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addIncludedFields_38_SDTest {

    // Simple POJO used for the test
    public static class Sample {
        public String a;
        public int b;
        private double c;
    }

    @Test
    public void testAddIncludedFields() {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Collection<String> fieldsToInclude = Arrays.asList("a", "c");

        // Act
        builder.addIncludedFields(Sample.class, fieldsToInclude);
        WriteOptions options = builder.build();                     // obtain the immutable options
        Map<Class<?>, Set<String>> includedMap = options.getIncludedFields(); // public accessor

        // Assert that the map contains an entry for Sample.class
        assertNotNull("includedFields map should not be null", includedMap);
        assertTrue("Map should contain the Sample class as a key", includedMap.containsKey(Sample.class));

        // Assert that the set of fields matches what we added
        Set<String> storedFields = includedMap.get(Sample.class);
        assertNotNull("Field set for Sample class should not be null", storedFields);
        assertEquals("Field set size should match the number of added fields", 2, storedFields.size());
        assertTrue("Field set should contain 'a'", storedFields.contains("a"));
        assertTrue("Field set should contain 'c'", storedFields.contains("c"));
    }
}
