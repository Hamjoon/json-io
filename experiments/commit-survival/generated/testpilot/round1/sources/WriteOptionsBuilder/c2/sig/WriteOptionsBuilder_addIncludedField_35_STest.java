package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link WriteOptionsBuilder#addIncludedField(Class, String)}.
 */
public class WriteOptionsBuilder_addIncludedField_35_STest {

    // Simple POJO used for the test
    public static class TestClass {
        public int field1;
        private String field2;
    }

    @Test
    public void testAddIncludedField() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – add two fields for the same class and capture the returned builder
        WriteOptionsBuilder returned = builder
                .addIncludedField(TestClass.class, "field1")
                .addIncludedField(TestClass.class, "field2");

        // Assert – the fluent API returns the same builder instance
        assertSame("addIncludedField should return the same builder for chaining", builder, returned);

        // Use reflection to inspect the private 'includedFields' map inside the builder
        Field includedMapField = WriteOptionsBuilder.class.getDeclaredField("includedFields");
        includedMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> includedMap = (Map<Class<?>, Set<String>>) includedMapField.get(builder);

        // The map must contain an entry for TestClass
        assertTrue("includedFields map should contain the TestClass key", includedMap.containsKey(TestClass.class));

        // The set of field names for TestClass must contain both added fields
        Set<String> fieldNames = includedMap.get(TestClass.class);
        assertNotNull("Field name set for TestClass should not be null", fieldNames);
        assertEquals("Exactly two fields should be recorded for TestClass", 2, fieldNames.size());
        assertTrue("field1 should be recorded as an included field", fieldNames.contains("field1"));
        assertTrue("field2 should be recorded as an included field", fieldNames.contains("field2"));
    }
}
