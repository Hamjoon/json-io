package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addExcludedFields_44_SBDTest {

    @Test
    public void testAddExcludedFields() throws Exception {
        // Arrange – create a builder and a map with excluded field names
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        Map<Class<?>, Collection<String>> map = new HashMap<>();
        map.put(String.class, Arrays.asList("value", "hashCode"));
        map.put(Integer.class, Collections.singleton("value"));

        // Act – invoke the method under test
        WriteOptionsBuilder returned = builder.addExcludedFields(map);

        // Assert – the method should return the same builder (fluent API)
        assertSame("addExcludedFields should return the same builder instance", builder, returned);

        // Use reflection to reach the internal WriteOptions and its excluded fields map
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object writeOptions = optionsField.get(builder);

        // The field name for excluded fields may differ between library versions.
        // Try the most common names, falling back if necessary.
        Field excludedField;
        try {
            excludedField = writeOptions.getClass().getDeclaredField("excludedFields");
        } catch (NoSuchFieldException e) {
            // Some versions use a different name (e.g., excludedFieldsMap)
            excludedField = writeOptions.getClass().getDeclaredField("excludedFieldsMap");
        }
        excludedField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Collection<String>> excludedMap =
                (Map<Class<?>, Collection<String>>) excludedField.get(writeOptions);

        // The internal map must contain the entries we supplied
        assertNotNull("Excluded fields map should not be null", excludedMap);
        assertEquals("Map should contain exactly two keys", 2, excludedMap.size());

        // Verify String.class entry
        Collection<String> stringFields = excludedMap.get(String.class);
        assertNotNull("String.class entry should exist", stringFields);
        assertTrue("String.class entry should contain 'value'", stringFields.contains("value"));
        assertTrue("String.class entry should contain 'hashCode'", stringFields.contains("hashCode"));
        assertEquals("String.class entry should contain exactly two fields", 2, stringFields.size());

        // Verify Integer.class entry
        Collection<String> intFields = excludedMap.get(Integer.class);
        assertNotNull("Integer.class entry should exist", intFields);
        assertTrue("Integer.class entry should contain 'value'", intFields.contains("value"));
        assertEquals("Integer.class entry should contain exactly one field", 1, intFields.size());
    }
}
