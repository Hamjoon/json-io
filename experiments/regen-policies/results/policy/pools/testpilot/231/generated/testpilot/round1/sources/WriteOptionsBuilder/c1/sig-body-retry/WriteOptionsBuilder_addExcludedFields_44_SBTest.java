package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Collection;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class WriteOptionsBuilder_addExcludedFields_44_SBTest {

    // Simple test classes used only for the purpose of the test
    private static class TestClassA { }
    private static class TestClassB { }

    @Test
    public void testAddExcludedFields() {
        // Arrange – create a builder and a map of excluded field names
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        Map<Class<?>, Collection<String>> excludedMap = new HashMap<>();
        excludedMap.put(TestClassA.class, Arrays.asList("fieldA1", "fieldA2"));
        excludedMap.put(TestClassB.class, Collections.singleton("fieldB1"));

        // Act – add the map to the builder
        builder.addExcludedFields(excludedMap);
        WriteOptions options = builder.build();

        // Assert – the built WriteOptions must contain the same excluded fields
        // Verify the collections for each class (order is not important)
        assertThat("Fields for TestClassA are not as expected",
                options.getExcludedFields(TestClassA.class),
                Matchers.containsInAnyOrder("fieldA1", "fieldA2"));

        assertThat("Fields for TestClassB are not as expected",
                options.getExcludedFields(TestClassB.class),
                Matchers.contains("fieldB1"));

        // Ensure that a class with no exclusions returns null (or an empty collection,
        // depending on the implementation contract)
        assertNull("Unexpected excluded fields for an unknown class",
                options.getExcludedFields(String.class));
    }
}
