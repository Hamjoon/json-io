package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collection;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addExcludedFields_43_SBTest {

    // Simple dummy class used for the test
    private static class DummyClass {
        public String fieldOne;
        public int fieldTwo;
    }

    @Test
    public void testAddExcludedFields() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Collection<String> excluded = Arrays.asList("fieldOne", "fieldTwo");

        // Act
        builder.addExcludedFields(DummyClass.class, excluded);

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The WriteOptions class holds a map named 'excludedFieldNames'
        Field excludedMapField = options.getClass().getDeclaredField("excludedFieldNames");
        excludedMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> excludedMap = (Map<Class<?>, Set<String>>) excludedMapField.get(options);

        // Assert that the map contains an entry for DummyClass
        assertTrue("Map should contain DummyClass as a key", excludedMap.containsKey(DummyClass.class));

        // Assert that the set associated with DummyClass contains the expected field names
        Set<String> actualExcluded = excludedMap.get(DummyClass.class);
        assertEquals("Exactly two fields should be excluded", 2, actualExcluded.size());
        assertTrue("fieldOne should be excluded", actualExcluded.contains("fieldOne"));
        assertTrue("fieldTwo should be excluded", actualExcluded.contains("fieldTwo"));
    }
}
