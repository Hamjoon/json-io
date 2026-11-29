package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_addIncludedField_35_SBDTest {

    // Simple test class with a field to be used in the test
    private static class TestClass {
        public String myField;
    }

    @Test
    public void testAddIncludedField() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – add a field to be included
        builder.addIncludedField(TestClass.class, "myField");

        // Use reflection to reach the private 'options' field inside WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The 'options' object holds a map called 'includedFieldNames'
        Field includedMapField = options.getClass().getDeclaredField("includedFieldNames");
        includedMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> includedMap = (Map<Class<?>, Set<String>>) includedMapField.get(options);

        // Assert that the map contains the class key
        assertTrue("Map should contain the TestClass key", includedMap.containsKey(TestClass.class));

        // Assert that the set for the class contains the field name we added
        Set<String> fields = includedMap.get(TestClass.class);
        assertNotNull("Field set for TestClass should not be null", fields);
        assertTrue("Field set should contain 'myField'", fields.contains("myField"));
        assertEquals("Field set should contain exactly one entry", 1, fields.size());

        // Act – add the same field again and verify the set does not grow (Set semantics)
        builder.addIncludedField(TestClass.class, "myField");
        assertEquals("Adding the same field again should not duplicate entries", 1, fields.size());

        // Act – add a second field for the same class
        builder.addIncludedField(TestClass.class, "anotherField");
        assertTrue("Field set should now contain 'anotherField'", fields.contains("anotherField"));
        assertEquals("Field set should now contain two entries", 2, fields.size());
    }
}
