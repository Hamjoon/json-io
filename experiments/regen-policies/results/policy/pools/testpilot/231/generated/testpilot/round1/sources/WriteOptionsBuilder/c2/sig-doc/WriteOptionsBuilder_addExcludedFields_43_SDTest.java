package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link WriteOptionsBuilder#addExcludedFields(Class, Collection)}.
 */
public class WriteOptionsBuilder_addExcludedFields_43_SDTest {

    /** Simple POJO used for the test. */
    public static class TestClass {
        public int a;
        public int b;
        public int c;
    }

    @Test
    public void testAddExcludedFields() throws Exception {
        // Arrange – create a builder and a collection of fields to exclude
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Collection<String> firstExcludes = Arrays.asList("a", "c");

        // Act – add the first collection of excluded fields
        builder.addExcludedFields(TestClass.class, firstExcludes);

        // Use reflection to obtain the internal map that stores excluded fields
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("excludedFields");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> excludedMap = (Map<Class<?>, Set<String>>) mapField.get(builder);

        // Assert – the map contains the expected entry and values
        assertNotNull("Excluded fields map should not be null", excludedMap);
        assertTrue("Map should contain entry for TestClass", excludedMap.containsKey(TestClass.class));
        Set<String> excludedSet = excludedMap.get(TestClass.class);
        assertThat("Initial excluded fields should match", excludedSet,
                Matchers.containsInAnyOrder("a", "c"));

        // Act – add another field to the same class
        builder.addExcludedFields(TestClass.class, Collections.singleton("b"));

        // Assert – the set now contains all three fields
        Set<String> updatedSet = excludedMap.get(TestClass.class);
        assertThat("After second addition, excluded fields should contain all three", updatedSet,
                Matchers.containsInAnyOrder("a", "b", "c"));
    }
}
