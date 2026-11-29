package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.*;

public class WriteOptionsBuilder_addIncludedFields_36_SDTest {

    // Simple POJO used for the test
    public static class Sample {
        public String a;
        public int b;
        private double c; // should be ignored because it's not listed
    }

    @Test
    public void testAddIncludedFields() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Collection<String> fieldsToInclude = Arrays.asList("a", "b");

        // Act
        builder.addIncludedFields(Sample.class, fieldsToInclude);

        // Use reflection to access the private 'includedFields' map inside WriteOptionsBuilder
        Field includedFieldsField = WriteOptionsBuilder.class.getDeclaredField("includedFields");
        includedFieldsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Collection<String>> includedFieldsMap =
                (Map<Class<?>, Collection<String>>) includedFieldsField.get(builder);

        // Assert
        assertNotNull("The includedFields map should not be null", includedFieldsMap);
        assertTrue("The map should contain the Sample class as a key",
                includedFieldsMap.containsKey(Sample.class));

        Collection<String> actualFields = includedFieldsMap.get(Sample.class);
        assertNotNull("The collection of fields for Sample should not be null", actualFields);
        // The builder should store exactly the fields we passed (order is not guaranteed)
        assertThat("The stored field collection should contain exactly the requested fields",
                actualFields, Matchers.containsInAnyOrder("a", "b"));
    }
}
