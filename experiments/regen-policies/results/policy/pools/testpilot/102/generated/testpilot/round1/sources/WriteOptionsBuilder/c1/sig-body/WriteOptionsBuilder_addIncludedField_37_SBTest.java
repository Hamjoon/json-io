package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addIncludedField_37_SBTest {

    // simple class used for testing
    private static class SampleClass {
        private String myField;
        private int otherField;
    }

    @Test
    public void testAddIncludedField() throws Exception {
        // arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // act – add two fields for the same class
        builder.addIncludedField(SampleClass.class, "myField");
        builder.addIncludedField(SampleClass.class, "otherField");

        // use reflection to reach the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // the 'options' object holds a map called 'includedFieldNames'
        Field mapField = options.getClass().getDeclaredField("includedFieldNames");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> includedMap = (Map<Class<?>, Set<String>>) mapField.get(options);

        // assert that the map contains an entry for SampleClass
        assertTrue("Map should contain SampleClass as a key", includedMap.containsKey(SampleClass.class));

        // assert that both field names were recorded
        Set<String> fields = includedMap.get(SampleClass.class);
        assertNotNull("Field set for SampleClass should not be null", fields);
        assertEquals("Exactly two fields should be recorded", 2, fields.size());
        assertTrue("myField should be recorded", fields.contains("myField"));
        assertTrue("otherField should be recorded", fields.contains("otherField"));
    }
}
