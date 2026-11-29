package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addExcludedField_38_SBDTest {

    /** Simple POJO used only for the class token in the test. */
    private static class Dummy {
        public String field1;
        public int field2;
    }

    @Test
    public void testAddExcludedField() throws Exception {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – add an excluded field for Dummy.class
        builder.addExcludedField(Dummy.class, "field1");
        // Add a second field to verify that the Set grows correctly
        builder.addExcludedField(Dummy.class, "field2");

        // Use reflection to reach the private WriteOptions instance inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside WriteOptions the map is called 'excludedFieldNames'
        Field mapField = options.getClass().getDeclaredField("excludedFieldNames");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> excludedMap = (Map<Class<?>, Set<String>>) mapField.get(options);

        // Assert – the map must contain an entry for Dummy.class
        assertTrue("Map should contain Dummy.class as a key", excludedMap.containsKey(Dummy.class));

        Set<String> excludedSet = excludedMap.get(Dummy.class);
        // The set must contain both field names we added
        assertEquals("Exactly two fields should be excluded for Dummy.class", 2, excludedSet.size());
        assertTrue("field1 should be excluded", excludedSet.contains("field1"));
        assertTrue("field2 should be excluded", excludedSet.contains("field2"));
    }
}
