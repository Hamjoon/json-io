package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collection;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_addIncludedFields_36_SDTest {

    // Simple POJO used for the test
    public static class TestClass {
        public int a;
        public String b;
        private double c;
    }

    @Test
    public void testAddIncludedFields() {
        // Arrange – create a builder and a collection of field names to include
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Collection<String> fieldsToInclude = Arrays.asList("a", "c");

        // Act – add the included fields and build the WriteOptions instance
        WriteOptions options = builder
                .addIncludedFields(TestClass.class, fieldsToInclude)
                .build();

        // Assert – the internal map of included fields must contain the class
        // and the exact set of field names we supplied
        Map<Class<?>, Set<String>> includedMap = options.getIncludedFields();

        assertThat("Included fields map should contain the test class",
                includedMap, hasKey(TestClass.class));

        Set<String> actualFields = includedMap.get(TestClass.class);
        assertThat("The set of included fields for TestClass should match the supplied collection",
                actualFields, containsInAnyOrder("a", "c"));
    }
}
