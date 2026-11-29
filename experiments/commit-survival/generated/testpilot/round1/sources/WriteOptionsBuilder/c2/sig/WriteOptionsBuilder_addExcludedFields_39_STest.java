package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_addExcludedFields_39_STest {

    // Simple POJO used for the test
    public static class Sample {
        public int a;
        public int b;
        public int c;
    }

    @Test
    public void testAddExcludedFields() throws Exception {
        // Arrange – create a builder and a collection of fields to exclude
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Collection<String> firstBatch = Arrays.asList("a", "c");

        // Act – add the excluded fields for Sample.class
        builder.addExcludedFields(Sample.class, firstBatch);

        // Use reflection to obtain the internal map that stores excluded fields.
        // The field name in WriteOptionsBuilder is "excludedFields" (as of the current library version).
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("excludedFields");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> excludedMap = (Map<Class<?>, Set<String>>) mapField.get(builder);

        // Assert – the map contains an entry for Sample.class with the correct field names
        assertThat("Excluded map should contain the Sample class key", excludedMap, hasKey(Sample.class));
        Set<String> excludedSet = excludedMap.get(Sample.class);
        assertNotNull("Excluded set for Sample should not be null", excludedSet);
        assertThat("Excluded set should contain exactly the fields added", excludedSet, containsInAnyOrder("a", "c"));

        // Act – add another field to the same class and verify that the set is merged, not replaced
        builder.addExcludedFields(Sample.class, Collections.singleton("b"));
        // Re‑read the map (the same reference is still valid)
        excludedSet = excludedMap.get(Sample.class);

        // Assert – the set now contains all three fields
        assertThat("After second addition, excluded set should contain all three fields",
                excludedSet, containsInAnyOrder("a", "b", "c"));
    }
}
