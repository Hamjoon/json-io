package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addExcludedField_42_SDTest {

    // Simple class used for the test
    public static class Sample {
        public String secret;
        public String visible;
    }

    @Test
    public void testAddExcludedField() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act
        builder.addExcludedField(Sample.class, "secret");

        // Build the WriteOptions instance that actually holds the excluded fields map
        WriteOptions options = builder.build();

        // Use reflection to obtain the private 'excludedFields' map inside WriteOptions
        Field excludedMapField = WriteOptions.class.getDeclaredField("excludedFields");
        excludedMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> excludedMap = (Map<Class<?>, Set<String>>) excludedMapField.get(options);

        // Assert that the map contains the entry for Sample.class
        assertNotNull("Excluded fields map should not be null", excludedMap);
        assertTrue("Map should contain the Sample class as a key", excludedMap.containsKey(Sample.class));

        // Assert that the set for Sample.class contains the field name "secret"
        Set<String> excludedSet = excludedMap.get(Sample.class);
        assertNotNull("Excluded field set for Sample should not be null", excludedSet);
        assertTrue("Excluded set should contain the field name 'secret'", excludedSet.contains("secret"));
        // Ensure that other fields are not inadvertently excluded
        assertFalse("Excluded set should not contain unrelated field name 'visible'", excludedSet.contains("visible"));
    }
}
