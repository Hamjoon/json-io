package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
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

    /** Simple POJO used for the test. */
    public static class SampleClass {
        public String a;
        public int b;
        public double c;
    }

    @Test
    public void testAddExcludedFields() throws Exception {
        // Arrange – create a builder and a map of excluded field names
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        Map<Class<?>, Collection<String>> excludedMap = new HashMap<>();
        excludedMap.put(SampleClass.class, Arrays.asList("a", "b"));

        // Act – add the excluded fields to the builder
        builder.addExcludedFields(excludedMap);

        // Assert – use reflection to verify the internal state of the builder
        Field excludedField = WriteOptionsBuilder.class.getDeclaredField("excludedFields");
        excludedField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Collection<String>> internalMap =
                (Map<Class<?>, Collection<String>>) excludedField.get(builder);

        assertNotNull("The internal excludedFields map should not be null", internalMap);
        assertTrue("The map should contain an entry for SampleClass",
                internalMap.containsKey(SampleClass.class));

        Collection<String> actualFields = internalMap.get(SampleClass.class);
        assertThat("The excluded field collection should contain the expected names",
                actualFields, Matchers.containsInAnyOrder("a", "b"));
    }
}
