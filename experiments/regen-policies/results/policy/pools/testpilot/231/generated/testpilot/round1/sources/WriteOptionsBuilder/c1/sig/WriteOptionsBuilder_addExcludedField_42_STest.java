package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addExcludedField_42_STest {

    // Simple POJO used for the test
    public static class TestClass {
        public String included;
        private String secret;
    }

    @Test
    public void testAddExcludedField() throws Exception {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – add an excluded field for TestClass
        builder.addExcludedField(TestClass.class, "secret");

        // Use reflection to obtain the internal map that stores excluded fields
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("excludedFields");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> excludedMap = (Map<Class<?>, Set<String>>) mapField.get(builder);

        // Assert – the map contains the class key
        assertNotNull("Excluded fields map should not be null", excludedMap);
        assertTrue("Map should contain the TestClass key", excludedMap.containsKey(TestClass.class));

        // Assert – the set for the class contains the excluded field name
        Set<String> fields = excludedMap.get(TestClass.class);
        assertNotNull("Field set for TestClass should not be null", fields);
        assertTrue("Field set should contain the excluded field name", fields.contains("secret"));
        assertEquals("Only one field should be excluded", 1, fields.size());

        // Adding the same field again must not create duplicates
        builder.addExcludedField(TestClass.class, "secret");
        assertEquals("Adding the same field again must not duplicate entries", 1, fields.size());

        // Adding a second field for the same class works as expected
        builder.addExcludedField(TestClass.class, "included");
        assertTrue("Field set should now also contain 'included'", fields.contains("included"));
        assertEquals("Two fields should now be excluded", 2, fields.size());
    }
}
