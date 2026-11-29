package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addExcludedField_42_SBDTest {

    @Test
    public void testAddExcludedField() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: add two excluded fields for the same class and one for a different class
        builder.addExcludedField(String.class, "firstField");
        builder.addExcludedField(String.class, "secondField");
        builder.addExcludedField(Integer.class, "intField");

        // Use reflection to reach the private WriteOptions instance inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The WriteOptions class holds a map called excludedFieldNames
        Field excludedMapField = options.getClass().getDeclaredField("excludedFieldNames");
        excludedMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> excludedMap = (Map<Class<?>, Set<String>>) excludedMapField.get(options);

        // Assert: the map contains the expected entries
        assertNotNull("excludedFieldNames map should not be null", excludedMap);
        assertTrue("Map should contain String.class as a key", excludedMap.containsKey(String.class));
        assertTrue("Map should contain Integer.class as a key", excludedMap.containsKey(Integer.class));

        Set<String> stringFields = excludedMap.get(String.class);
        Set<String> intFields = excludedMap.get(Integer.class);

        assertEquals("String.class should have exactly 2 excluded fields", 2, stringFields.size());
        assertTrue("String.class excluded fields should contain 'firstField'", stringFields.contains("firstField"));
        assertTrue("String.class excluded fields should contain 'secondField'", stringFields.contains("secondField"));

        assertEquals("Integer.class should have exactly 1 excluded field", 1, intFields.size());
        assertTrue("Integer.class excluded fields should contain 'intField'", intFields.contains("intField"));
    }
}
