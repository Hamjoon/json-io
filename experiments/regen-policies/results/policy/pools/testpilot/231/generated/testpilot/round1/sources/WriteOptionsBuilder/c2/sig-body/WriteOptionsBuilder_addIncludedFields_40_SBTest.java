package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.util.*;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_addIncludedFields_40_SBTest {

    // Simple POJO used for class key in the test
    public static class DummyClass {
        public String field1;
        public int field2;
    }

    @Test
    public void testAddIncludedFields() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        List<String> firstFields = Arrays.asList("field1", "field2");
        List<String> secondFields = Collections.singletonList("field3");

        // Act – first addition
        builder.addIncludedFields(DummyClass.class, firstFields);
        // Act – second addition (should merge with the first)
        builder.addIncludedFields(DummyClass.class, secondFields);

        // Use reflection to reach the private 'options' field inside WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, retrieve the 'includedFieldNames' map
        Field mapField = options.getClass().getDeclaredField("includedFieldNames");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> includedMap = (Map<Class<?>, Set<String>>) mapField.get(options);

        // Assert that the map contains an entry for DummyClass
        assertTrue("Map should contain DummyClass as a key", includedMap.containsKey(DummyClass.class));

        // Retrieve the set of field names for DummyClass
        Set<String> fieldSet = includedMap.get(DummyClass.class);

        // Verify that all expected field names are present and no unexpected ones exist
        Set<String> expected = new LinkedHashSet<>(Arrays.asList("field1", "field2", "field3"));
        assertEquals("Field set should contain exactly the merged field names", expected, fieldSet);
    }
}
