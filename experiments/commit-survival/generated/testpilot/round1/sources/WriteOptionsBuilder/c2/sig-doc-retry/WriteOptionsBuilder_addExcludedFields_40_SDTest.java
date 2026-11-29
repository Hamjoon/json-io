package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addExcludedFields_40_SDTest {

    @Test
    public void testAddExcludedFields() throws Exception {
        // Prepare a map of classes to field names that should be excluded
        Map<Class<?>, Collection<String>> excludedMap = new HashMap<>();
        excludedMap.put(String.class, Collections.singletonList("value"));
        excludedMap.put(Integer.class, new HashSet<>(Arrays.asList("intValue", "another")));

        // Create a fresh builder and add the excluded fields
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addExcludedFields(excludedMap);

        // -----------------------------------------------------------------
        // The WriteOptionsBuilder does not store the excluded fields directly.
        // It delegates to an internal WriteOptions instance (field name: "options").
        // The WriteOptions class holds the actual map (field name: "excludedFields").
        // -----------------------------------------------------------------
        // Obtain the internal WriteOptions instance
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object writeOptions = optionsField.get(builder);

        // Obtain the excludedFields map from the WriteOptions instance
        Field excludedField = writeOptions.getClass().getDeclaredField("excludedFields");
        excludedField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Collection<String>> internalMap =
                (Map<Class<?>, Collection<String>>) excludedField.get(writeOptions);

        // Verify that the internal map reflects the data we supplied
        assertNotNull("Internal excludedFields map should not be null", internalMap);
        assertEquals("Internal map should contain two class entries", 2, internalMap.size());

        Collection<String> stringFields = internalMap.get(String.class);
        assertNotNull("String class entry should exist", stringFields);
        assertTrue("String class entry should contain 'value'", stringFields.contains("value"));

        Collection<String> integerFields = internalMap.get(Integer.class);
        assertNotNull("Integer class entry should exist", integerFields);
        assertTrue("Integer class entry should contain 'intValue'", integerFields.contains("intValue"));
        assertTrue("Integer class entry should contain 'another'", integerFields.contains("another"));
    }
}
