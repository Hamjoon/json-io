package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addExcludedField_42_SDTest {

    // Simple class used for testing field exclusion
    public static class TestClass {
        public String secret;
        public int id;
    }

    @Test
    public void testAddExcludedField() throws Exception {
        // Arrange – create a builder and add an excluded field for TestClass
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addExcludedField(TestClass.class, "secret");

        // Act – build the WriteOptions instance that actually stores the excluded fields
        Object writeOptions = builder.build();   // WriteOptionsBuilder builds a WriteOptions object

        // The WriteOptions class keeps the map in a private field named "excludedFields"
        Field excludedMapField = writeOptions.getClass().getDeclaredField("excludedFields");
        excludedMapField.setAccessible(true);
        Object rawMap = excludedMapField.get(writeOptions);

        // Assert – the map must be non‑null, contain the class key and the field name
        assertNotNull("The excludedFields map should not be null", rawMap);
        assertTrue("The excludedFields field should be a Map", rawMap instanceof Map);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> excludedMap = (Map<Class<?>, Set<String>>) rawMap;

        assertTrue("Map should contain the TestClass key", excludedMap.containsKey(TestClass.class));
        Set<String> fields = excludedMap.get(TestClass.class);
        assertNotNull("Field set for TestClass should not be null", fields);
        assertTrue("Field set should contain the excluded field name 'secret'", fields.contains("secret"));
    }
}
