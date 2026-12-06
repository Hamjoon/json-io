package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link WriteOptionsBuilder#addIncludedFields(java.util.Map)}.
 */
public class WriteOptionsBuilder_addIncludedFields_39_SDTest {

    /** Simple POJO used for the test. */
    public static class TestPojo {
        public String fieldOne;
        public int fieldTwo;
    }

    @Test
    public void testAddIncludedFields() {
        // Prepare a map of class -> fields to include
        Map<Class<?>, Collection<String>> includeMap = new HashMap<>();
        includeMap.put(TestPojo.class, Arrays.asList("fieldOne", "fieldTwo"));

        // Build the options using the builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addIncludedFields(includeMap);
        WriteOptions options = builder.build();

        // Retrieve the included fields for TestPojo via the WriteOptions API
        Collection<String> fields = options.getIncludedFields(TestPojo.class);

        // Verify that the collection is not null and contains exactly the specified field names
        assertNotNull("Field collection for TestPojo should not be null", fields);
        assertThat("Field collection should contain exactly the specified field names",
                fields, Matchers.containsInAnyOrder("fieldOne", "fieldTwo"));
    }
}
