package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_addIncludedField_37_SDTest {

    // Simple POJO used for the test
    public static class TestClass {
        public int value;
    }

    @Test
    public void testAddIncludedField() throws Exception {
        // Arrange – create a builder and add a single included field
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addIncludedField(TestClass.class, "value");

        // Act – obtain the internal map that stores the included fields.
        // The map lives inside the WriteOptions instance that the builder creates.
        // First get the WriteOptions object from the builder.
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object writeOptions = optionsField.get(builder);

        // Then get the 'includedFields' map from that WriteOptions instance.
        Field includedMapField = writeOptions.getClass().getDeclaredField("includedFields");
        includedMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> includedMap =
                (Map<Class<?>, Set<String>>) includedMapField.get(writeOptions);

        // Assert – the map contains the expected entry
        assertNotNull("Included fields map should not be null", includedMap);
        assertThat("Map should contain exactly one entry", includedMap, aMapWithSize(1));
        assertTrue("Map should contain the TestClass key", includedMap.containsKey(TestClass.class));

        Set<String> fields = includedMap.get(TestClass.class);
        assertNotNull("Field set for TestClass should not be null", fields);
        assertThat("Field set should contain the added field name", fields, hasItem("value"));
    }
}
