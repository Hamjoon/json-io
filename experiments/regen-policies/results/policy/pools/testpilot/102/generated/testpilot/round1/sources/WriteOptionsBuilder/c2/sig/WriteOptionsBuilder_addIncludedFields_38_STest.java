package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import java.util.Arrays;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link WriteOptionsBuilder#addIncludedFields(Class, java.util.Collection)}.
 */
public class WriteOptionsBuilder_addIncludedFields_38_STest {

    // Simple POJO used for the test
    private static class TestClass {
        public String field1;
        public int field2;
        public boolean field3;
    }

    @Test
    public void testAddIncludedFields() {
        // Arrange: create a builder and two collections of field names
        WriteOptionsBuilder builder = WriteOptionsBuilder.builder();

        // First call adds two fields
        builder.addIncludedFields(TestClass.class, Arrays.asList("field1", "field2"));
        // Second call adds another field for the same class (should be merged)
        builder.addIncludedFields(TestClass.class, Collections.singleton("field3"));

        // Act: build the WriteOptions instance
        WriteOptions options = builder.build();

        // Assert: the included‑fields map contains the expected entry and values
        Map<Class<?>, Set<String>> includedMap = options.getIncludedFields();
        assertNotNull("Included fields map must not be null", includedMap);

        Set<String> fields = includedMap.get(TestClass.class);
        assertNotNull("Fields set for TestClass must not be null", fields);
        assertThat("Fields set must contain exactly the three added names",
                fields, Matchers.containsInAnyOrder("field1", "field2", "field3"));
    }
}
