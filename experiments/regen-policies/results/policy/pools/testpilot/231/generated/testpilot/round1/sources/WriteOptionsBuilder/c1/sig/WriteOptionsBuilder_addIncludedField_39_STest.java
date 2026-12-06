package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link WriteOptionsBuilder#addIncludedField(Class, String)}.
 */
public class WriteOptionsBuilder_addIncludedField_39_STest {

    // Simple POJO used for the test
    public static class Dummy {
        public int a;
        public int b;
    }

    @Test
    public void testAddIncludedField() throws Exception {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – add included fields for two different classes
        builder.addIncludedField(Dummy.class, "a");
        builder.addIncludedField(Dummy.class, "b");
        builder.addIncludedField(String.class, "value");

        // Use reflection to reach the internal WriteOptions instance
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object writeOptions = optionsField.get(builder);
        assertNotNull("WriteOptions instance should not be null", writeOptions);

        // Inside WriteOptions there is a map named 'includedFields' (Class -> Set<String>)
        Field incMapField = writeOptions.getClass().getDeclaredField("includedFields");
        incMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> incMap = (Map<Class<?>, Set<String>>) incMapField.get(writeOptions);
        assertNotNull("includedFields map should be instantiated", incMap);

        // Assert that the map contains the expected entries
        assertThat("Map should contain Dummy class", incMap.keySet(), hasItem(Dummy.class));
        assertThat("Map should contain String class", incMap.keySet(), hasItem(String.class));

        Set<String> dummyFields = incMap.get(Dummy.class);
        assertNotNull("Dummy entry should have a non‑null set", dummyFields);
        assertThat("Dummy's included fields should contain 'a' and 'b'", dummyFields, containsInAnyOrder("a", "b"));

        Set<String> stringFields = incMap.get(String.class);
        assertNotNull("String entry should have a non‑null set", stringFields);
        assertThat("String's included fields should contain 'value'", stringFields, contains("value"));
    }
}
