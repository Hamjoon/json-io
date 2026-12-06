package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addExcludedField_40_SBDTest {

    // Simple class used for the test
    private static class TestClass {
        public String secret;
        public String other;
    }

    /**
     * Verifies that {@link WriteOptionsBuilder#addExcludedField(Class, String)} correctly records
     * the excluded field name for the supplied class and that subsequent calls for the same class
     * accumulate field names in the same set.
     */
    @Test
    public void testAddExcludedField() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – add two excluded fields for the same class
        builder.addExcludedField(TestClass.class, "secret");
        builder.addExcludedField(TestClass.class, "other");

        // Use reflection to reach the internal map that stores the excluded fields
        // WriteOptionsBuilder has a private field named "options" of type WriteOptions
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object writeOptions = optionsField.get(builder);

        // WriteOptions has a private field named "excludedFieldNames"
        Field excludedMapField = writeOptions.getClass().getDeclaredField("excludedFieldNames");
        excludedMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> excludedMap = (Map<Class<?>, Set<String>>) excludedMapField.get(writeOptions);

        // Assert – the map contains an entry for TestClass
        assertNotNull("The excludedFieldNames map should not be null", excludedMap);
        assertTrue("The map should contain the TestClass key", excludedMap.containsKey(TestClass.class));

        // Assert – the set for TestClass contains both field names
        Set<String> fields = excludedMap.get(TestClass.class);
        assertNotNull("The set of excluded fields for TestClass should not be null", fields);
        assertEquals("The set should contain exactly two excluded field names", 2, fields.size());
        assertTrue("The set should contain 'secret'", fields.contains("secret"));
        assertTrue("The set should contain 'other'", fields.contains("other"));
    }
}
