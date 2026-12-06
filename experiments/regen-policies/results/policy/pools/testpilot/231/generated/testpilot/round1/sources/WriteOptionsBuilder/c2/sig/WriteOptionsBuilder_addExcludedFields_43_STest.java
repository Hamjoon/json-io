package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import java.util.Arrays;
import java.util.Collection;
import java.util.Map;
import java.util.Set;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_addExcludedFields_43_STest {

    // Simple POJO used for the test
    public static class TestClass {
        public String field1;
        public int field2;
        public boolean field3;
    }

    @Test
    public void testAddExcludedFields() {
        // Arrange: create a builder and a collection of field names to exclude
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Collection<String> excluded = Arrays.asList("field1", "field2");

        // Act: add the excluded fields for TestClass and build the options
        builder.addExcludedFields(TestClass.class, excluded);
        WriteOptions options = builder.build();

        // Assert: the WriteOptions should contain the excluded fields for TestClass
        Map<Class<?>, Set<String>> map = options.getExcludedFields();
        assertNotNull("Excluded fields map should not be null", map);
        assertTrue("Map should contain entry for TestClass", map.containsKey(TestClass.class));

        Set<String> actualExcluded = map.get(TestClass.class);
        assertNotNull("Excluded field set for TestClass should not be null", actualExcluded);
        assertEquals("Exactly two fields should be excluded", 2, actualExcluded.size());
        assertTrue("field1 should be excluded", actualExcluded.contains("field1"));
        assertTrue("field2 should be excluded", actualExcluded.contains("field2"));
        // Ensure that a non‑excluded field is not present
        assertFalse("field3 should not be excluded", actualExcluded.contains("field3"));
    }
}
