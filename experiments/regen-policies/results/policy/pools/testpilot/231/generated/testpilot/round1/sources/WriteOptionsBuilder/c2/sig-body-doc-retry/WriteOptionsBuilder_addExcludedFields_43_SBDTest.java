package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.*;
import java.lang.reflect.*;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addExcludedFields_43_SBDTest {

    // Simple POJO used for the test
    public static class Sample {
        public String a;
        public int b;
        public double c;
    }

    @Test
    public void testAddExcludedFields() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Collection<String> firstBatch = Arrays.asList("a", "b");
        Collection<String> secondBatch = Collections.singletonList("c");

        // Act – first addition
        builder.addExcludedFields(Sample.class, firstBatch);
        // Act – second addition (to verify cumulative behavior)
        builder.addExcludedFields(Sample.class, secondBatch);

        // Use reflection to reach the private 'options' field inside WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, retrieve the 'excludedFieldNames' map
        Field mapField = options.getClass().getDeclaredField("excludedFieldNames");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> excludedMap = (Map<Class<?>, Set<String>>) mapField.get(options);

        // Assert that the map contains an entry for Sample.class
        assertTrue("Map should contain Sample.class as a key", excludedMap.containsKey(Sample.class));

        // Retrieve the set of excluded field names for Sample.class
        Set<String> excludedFields = excludedMap.get(Sample.class);
        assertNotNull("Excluded fields set should not be null", excludedFields);

        // Verify that all expected field names are present
        List<String> expected = Arrays.asList("a", "b", "c");
        assertThat("Excluded fields should contain all added names",
                excludedFields, Matchers.containsInAnyOrder(expected.toArray()));
    }
}
