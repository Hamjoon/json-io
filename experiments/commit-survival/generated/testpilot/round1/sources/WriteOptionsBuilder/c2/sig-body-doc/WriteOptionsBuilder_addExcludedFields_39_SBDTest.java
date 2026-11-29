package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addExcludedFields_39_SBDTest {

    // Simple POJO used only for its Class object in the test
    private static class Sample {
        public String a;
        public String b;
        public String c;
    }

    @Test
    public void testAddExcludedFields() throws Exception {
        // Arrange – create a builder and the collections of field names to exclude
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – add two fields, then add a third field for the same class
        builder.addExcludedFields(Sample.class, Arrays.asList("a", "b"));
        builder.addExcludedFields(Sample.class, Collections.singletonList("c"));

        // Build the WriteOptions instance that holds the configuration
        WriteOptions options = builder.build();

        // Use reflection to obtain the private map that stores excluded field names
        Field mapField = WriteOptions.class.getDeclaredField("excludedFieldNames");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> excludedMap = (Map<Class<?>, Set<String>>) mapField.get(options);

        // Assert – the map contains an entry for Sample.class
        assertNotNull("Excluded map should not be null", excludedMap);
        assertTrue("Map should contain Sample.class as a key", excludedMap.containsKey(Sample.class));

        // Retrieve the set of excluded field names for Sample.class
        Set<String> excludedFields = excludedMap.get(Sample.class);

        // Verify that all three fields have been recorded and no extra fields are present
        assertEquals("Exactly three fields should be excluded", 3, excludedFields.size());
        assertTrue("Field 'a' should be excluded", excludedFields.contains("a"));
        assertTrue("Field 'b' should be excluded", excludedFields.contains("b"));
        assertTrue("Field 'c' should be excluded", excludedFields.contains("c"));
    }
}
