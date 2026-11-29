package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link WriteOptionsBuilder#addIncludedField(Class, String)}.
 */
public class WriteOptionsBuilder_addIncludedField_35_SDTest {

    // Simple POJO used for the test
    public static class TestClass {
        public int value;
        public String other;
    }

    @Test
    public void testAddIncludedField() {
        // Arrange: create a builder and add two fields for the same class
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addIncludedField(TestClass.class, "value");
        builder.addIncludedField(TestClass.class, "other");

        // Act: build the WriteOptions instance
        WriteOptions options = builder.build();

        // Assert: the included‑fields map contains the class and both field names
        Map<Class<?>, Set<String>> included = options.getIncludedFields();
        assertNotNull("Included fields map should not be null", included);
        assertThat("Map should contain the test class as a key",
                included.keySet(), Matchers.hasItem(TestClass.class));

        Set<String> fields = included.get(TestClass.class);
        assertNotNull("Field set for TestClass should not be null", fields);
        assertThat("Field set should contain both added field names",
                fields, Matchers.containsInAnyOrder("value", "other"));
    }
}
