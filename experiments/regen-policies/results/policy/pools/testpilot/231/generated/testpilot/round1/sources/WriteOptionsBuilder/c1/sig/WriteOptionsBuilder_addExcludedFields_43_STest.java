package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class WriteOptionsBuilder_addExcludedFields_43_STest {

    // Simple class used for testing excluded fields
    static class Sample {
        public int a;
        public String b;
    }

    @Test
    public void testAddExcludedFields() {
        // Arrange: create a builder and a list of fields to exclude
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        List<String> excluded = Arrays.asList("a", "b");

        // Act: add the excluded fields for the Sample class and build the options
        builder.addExcludedFields(Sample.class, excluded);
        WriteOptions options = builder.build();

        // Assert: the WriteOptions should contain the excluded fields for Sample
        Map<Class<?>, Set<String>> excludedMap = options.getExcludedFields();
        assertNotNull("Excluded fields map should not be null", excludedMap);
        assertTrue("Map should contain Sample class", excludedMap.containsKey(Sample.class));

        Set<String> actualExcluded = excludedMap.get(Sample.class);
        assertNotNull("Excluded field set for Sample should not be null", actualExcluded);
        assertEquals("Number of excluded fields should match", excluded.size(), actualExcluded.size());
        assertThat(actualExcluded, Matchers.containsInAnyOrder("a", "b"));
    }
}
