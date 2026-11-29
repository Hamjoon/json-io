package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collection;
import java.util.Map;
import java.util.Set;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_addIncludedFields_40_SBDTest {

    // Simple POJO used for the test
    public static class Sample {
        public String first;
        public int second;
        private double hidden;
    }

    @Test
    public void testAddIncludedFields() {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Collection<String> fieldsToInclude = Arrays.asList("first", "second");

        // Act
        builder.addIncludedFields(Sample.class, fieldsToInclude);
        WriteOptions options = builder.build();

        // Assert
        // Use the public accessor provided by WriteOptions to retrieve the map of included fields
        Map<Class<?>, Set<String>> map = options.getIncludedFieldNames();

        assertThat("Map of included fields should contain the Sample class",
                map, hasKey(Sample.class));

        Set<String> included = map.get(Sample.class);
        assertThat("Included field set should contain exactly the supplied field names",
                included, containsInAnyOrder("first", "second"));
    }
}
