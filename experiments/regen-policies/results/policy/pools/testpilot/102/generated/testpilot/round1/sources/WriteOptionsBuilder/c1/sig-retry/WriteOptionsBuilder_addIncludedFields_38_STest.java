package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collection;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addIncludedFields_38_STest {

    // Simple test class used for the include‑field test
    private static class TestClass {
        public String field1;
        public int field2;
    }

    @Test
    public void testAddIncludedFields() throws Exception {
        // Arrange – create a builder and a collection of field names to include
        // Use the public constructor because the static builder() method does not exist in this version.
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Collection<String> fieldsToInclude = Arrays.asList("field1", "field2");

        // Act – add the included fields for TestClass
        WriteOptionsBuilder returned = builder.addIncludedFields(TestClass.class, fieldsToInclude);

        // Assert – the method returns the same builder (fluent API)
        assertSame("addIncludedFields should return the same builder instance", builder, returned);

        // Use reflection to inspect the private 'includedFields' map inside WriteOptionsBuilder
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("includedFields");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Collection<String>> includedMap = (Map<Class<?>, Collection<String>>) mapField.get(builder);

        // The map must contain exactly one entry for TestClass
        assertNotNull("includedFields map should not be null", includedMap);
        assertEquals("includedFields map should contain exactly one entry", 1, includedMap.size());
        assertTrue("includedFields map should contain the TestClass key", includedMap.containsKey(TestClass.class));

        // The collection stored for TestClass must match the supplied field names (order not important)
        Collection<String> storedFields = includedMap.get(TestClass.class);
        assertNotNull("Stored field collection should not be null", storedFields);
        assertEquals("Stored field collection size should match input", fieldsToInclude.size(), storedFields.size());
        assertTrue("Stored field collection should contain 'field1'", storedFields.contains("field1"));
        assertTrue("Stored field collection should contain 'field2'", storedFields.contains("field2"));
    }
}
