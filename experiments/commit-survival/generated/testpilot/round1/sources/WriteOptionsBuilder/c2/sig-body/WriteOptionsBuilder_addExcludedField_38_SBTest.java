package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addExcludedField_38_SBTest {

    @Test
    public void testAddExcludedField() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: add two excluded fields for the same class
        builder.addExcludedField(String.class, "firstField");
        builder.addExcludedField(String.class, "secondField");

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The 'options' object holds a private Map<Class<?>, Set<String>> called 'excludedFieldNames'
        Field mapField = options.getClass().getDeclaredField("excludedFieldNames");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> excludedMap = (Map<Class<?>, Set<String>>) mapField.get(options);

        // Assert that the map contains the expected entry
        assertNotNull("excludedFieldNames map should not be null", excludedMap);
        assertTrue("Map should contain the String class as a key", excludedMap.containsKey(String.class));

        Set<String> fields = excludedMap.get(String.class);
        assertNotNull("Set of excluded fields for String.class should not be null", fields);
        assertEquals("Exactly two fields should have been added", 2, fields.size());
        assertTrue("Set should contain 'firstField'", fields.contains("firstField"));
        assertTrue("Set should contain 'secondField'", fields.contains("secondField"));
    }
}
