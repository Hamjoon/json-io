package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addIncludedField_35_SDTest {

    @Test
    public void testAddIncludedField() throws Exception {
        // simple POJO used for the test
        class Sample {
            public int a;
            public int b;
        }

        // obtain a fresh builder instance
        WriteOptionsBuilder builder = WriteOptionsBuilder.builder();

        // add a single field to be included for Sample.class
        builder.addIncludedField(Sample.class, "a");

        // The builder keeps the included fields in a private map.
        // Use reflection to verify that the map was populated correctly.
        Field includedFieldsField = WriteOptionsBuilder.class.getDeclaredField("includedFields");
        includedFieldsField.setAccessible(true);
        Object rawMap = includedFieldsField.get(builder);
        assertNotNull("includedFields map should not be null", rawMap);
        assertTrue("includedFields should be a Map", rawMap instanceof Map);

        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> includedFields = (Map<Class<?>, Set<String>>) rawMap;

        // Verify that the map contains the entry for Sample.class
        assertTrue("Map should contain the Sample class as a key", includedFields.containsKey(Sample.class));

        Set<String> fields = includedFields.get(Sample.class);
        assertNotNull("Field set for Sample class should not be null", fields);
        assertEquals("Only one field should have been added", 1, fields.size());
        assertTrue("Field set should contain the name 'a'", fields.contains("a"));
    }
}
