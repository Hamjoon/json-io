package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addExcludedField_40_SBTest {

    // Simple class used for the test – the field name does not need to exist.
    private static class Dummy {
        public String hidden;
    }

    @Test
    public void testAddExcludedField() throws Exception {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – add an excluded field for Dummy.class
        builder.addExcludedField(Dummy.class, "hidden");

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object there is a map called 'excludedFieldNames'
        Field mapField = options.getClass().getDeclaredField("excludedFieldNames");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> excludedMap = (Map<Class<?>, Set<String>>) mapField.get(options);

        // Assert – the map contains the class key and the field name in its set
        assertNotNull("The excludedFieldNames map should not be null", excludedMap);
        assertTrue("The map should contain the Dummy class as a key", excludedMap.containsKey(Dummy.class));

        Set<String> fields = excludedMap.get(Dummy.class);
        assertNotNull("The set of excluded fields for Dummy should not be null", fields);
        assertEquals("Exactly one field should be excluded for Dummy", 1, fields.size());
        assertTrue("The excluded field name should be 'hidden'", fields.contains("hidden"));
    }
}
