package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_addIncludedField_35_SBTest {

    @Test
    public void testAddIncludedField() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – add two fields for the same class and one field for a different class
        builder.addIncludedField(String.class, "firstField");
        builder.addIncludedField(String.class, "secondField");
        builder.addIncludedField(Integer.class, "intField");

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, retrieve the 'includedFieldNames' map
        Field incMapField = options.getClass().getDeclaredField("includedFieldNames");
        incMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> incMap = (Map<Class<?>, Set<String>>) incMapField.get(options);

        // Assert that the map contains the expected entries
        assertThat("Map should contain exactly two classes", incMap.keySet(), containsInAnyOrder(String.class, Integer.class));

        Set<String> stringFields = incMap.get(String.class);
        assertNotNull("String class entry must not be null", stringFields);
        assertThat("String class should have both fields", stringFields, containsInAnyOrder("firstField", "secondField"));
        assertEquals("String class should have exactly 2 fields", 2, stringFields.size());

        Set<String> intFields = incMap.get(Integer.class);
        assertNotNull("Integer class entry must not be null", intFields);
        assertThat("Integer class should have its single field", intFields, contains("intField"));
        assertEquals("Integer class should have exactly 1 field", 1, intFields.size());

        // Adding the same field again must not create duplicates (Set semantics)
        builder.addIncludedField(String.class, "firstField");
        // Re‑read the map after the additional call
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> incMapAfter = (Map<Class<?>, Set<String>>) incMapField.get(options);
        Set<String> stringFieldsAfter = incMapAfter.get(String.class);
        assertThat("Duplicate field should not be added", stringFieldsAfter, containsInAnyOrder("firstField", "secondField"));
        assertEquals("Size must remain unchanged after duplicate add", 2, stringFieldsAfter.size());
    }
}
