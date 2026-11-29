package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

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
    public void testAddExcludedField() {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – add an excluded field for TestClass
        builder.addExcludedField(TestClass.class, "secret");

        // Retrieve the map via the public WriteOptions API (no reflection)
        WriteOptions options = builder.build();
        Map<Class<?>, Set<String>> excludedMap = options.getExcludedFields();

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
        options = builder.build();
        fields = options.getExcludedFields().get(TestClass.class);
        assertEquals("Adding the same field again must not duplicate entries", 1, fields.size());

        // Adding a second field for the same class works as expected
        builder.addExcludedField(TestClass.class, "included");
        options = builder.build();
        fields = options.getExcludedFields().get(TestClass.class);
        assertTrue("Field set should now also contain 'included'", fields.contains("included"));
        assertEquals("Two fields should now be excluded", 2, fields.size());
    }
}
