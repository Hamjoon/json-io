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
 * Tests for {@link WriteOptionsBuilder#addExcludedFields(java.util.Map)}.
 */
public class WriteOptionsBuilder_addExcludedFields_44_STest {

    @Test
    public void testAddExcludedFields() {
        // First set of excluded field names
        Map<Class<?>, Collection<String>> first = new HashMap<>();
        first.put(String.class, Arrays.asList("value", "hash"));

        // Build the options with the first map
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addExcludedFields(first);
        WriteOptions opts = builder.build();

        // Verify that the fields were stored correctly
        assertNotNull("Excluded fields map should not be null", opts.getExcludedFields());
        Collection<String> stringFields = opts.getExcludedFields().get(String.class);
        assertNotNull("Excluded fields for String.class should not be null", stringFields);
        assertThat(stringFields, Matchers.containsInAnyOrder("value", "hash"));

        // Second set of excluded field names – should be merged with the first
        Map<Class<?>, Collection<String>> second = new HashMap<>();
        second.put(String.class, Arrays.asList("case"));

        builder.addExcludedFields(second);
        opts = builder.build();

        // Verify that the merge produced the union of both collections
        Collection<String> mergedFields = opts.getExcludedFields().get(String.class);
        assertNotNull("Merged excluded fields for String.class should not be null", mergedFields);
        assertThat(mergedFields, Matchers.containsInAnyOrder("value", "hash", "case"));
    }
}
