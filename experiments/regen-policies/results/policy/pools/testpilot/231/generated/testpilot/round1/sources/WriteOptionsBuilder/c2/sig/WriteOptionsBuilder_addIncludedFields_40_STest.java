package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link WriteOptionsBuilder#addIncludedFields(Class, java.util.Collection)}.
 */
public class WriteOptionsBuilder_addIncludedFields_40_STest {

    // Simple POJO used for the test
    public static class TestClass {
        public String field1;
        public int field2;
        public boolean field3;
    }

    @Test
    public void testAddIncludedFields() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // first addition of fields
        builder.addIncludedFields(TestClass.class, Arrays.asList("field1", "field2"));
        // second addition – should merge with the first
        builder.addIncludedFields(TestClass.class, Collections.singleton("field3"));

        // Use reflection to inspect the private 'includedFields' map inside the builder
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("includedFields");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> includedMap = (Map<Class<?>, Set<String>>) mapField.get(builder);

        assertNotNull("includedFields map must not be null", includedMap);
        assertTrue("Map must contain entry for TestClass", includedMap.containsKey(TestClass.class));

        Set<String> fields = includedMap.get(TestClass.class);
        assertThat("All fields must be present after merging",
                fields, Matchers.containsInAnyOrder("field1", "field2", "field3"));

        // Verify that passing a null class results in an exception (implementation throws NPE or IAE)
        try {
            builder.addIncludedFields(null, Collections.singleton("any"));
            fail("Expected NullPointerException or IllegalArgumentException for null class");
        } catch (NullPointerException | IllegalArgumentException ignored) {
        }

        // Verify that passing a null collection results in an exception
        try {
            builder.addIncludedFields(TestClass.class, null);
            fail("Expected NullPointerException or IllegalArgumentException for null collection");
        } catch (NullPointerException | IllegalArgumentException ignored) {
        }
    }
}
