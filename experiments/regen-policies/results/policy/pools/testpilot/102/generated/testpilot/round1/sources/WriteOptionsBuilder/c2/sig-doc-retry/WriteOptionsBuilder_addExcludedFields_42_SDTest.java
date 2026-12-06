package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link WriteOptionsBuilder#addExcludedFields(java.util.Map)}.
 */
public class WriteOptionsBuilder_addExcludedFields_42_SDTest {

    // Simple POJO used for the test
    public static class MyClass {
        public int a;
        public int b;
        public int c;
    }

    @Test
    public void testAddExcludedFields() throws Exception {
        // Arrange – create a map of excluded field names for MyClass
        Map<Class<?>, Collection<String>> excludedMap = new HashMap<>();
        excludedMap.put(MyClass.class, Arrays.asList("a", "c"));

        // Act – add the excluded fields to a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addExcludedFields(excludedMap);
        WriteOptions options = builder.build();   // obtain the built WriteOptions instance

        // Assert – use reflection to inspect the private 'excludedFields' field inside WriteOptions
        Field field = WriteOptions.class.getDeclaredField("excludedFields");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Collection<String>> internalMap =
                (Map<Class<?>, Collection<String>>) field.get(options);

        assertNotNull("The internal excludedFields map should not be null", internalMap);
        assertTrue("The internal map should contain MyClass as a key", internalMap.containsKey(MyClass.class));

        Collection<String> actualExcluded = internalMap.get(MyClass.class);
        assertNotNull("The collection of excluded field names for MyClass should not be null", actualExcluded);
        assertThat("The excluded field names should match the supplied list",
                actualExcluded, Matchers.containsInAnyOrder("a", "c"));
    }
}
