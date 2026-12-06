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

public class WriteOptionsBuilder_addExcludedFields_44_STest {

    @Test
    public void testAddExcludedFields() {
        // Prepare a map of classes to field names that should be excluded
        Map<Class<?>, Collection<String>> excluded = new HashMap<>();
        excluded.put(String.class, Arrays.asList("value", "hash"));
        excluded.put(Integer.class, Collections.singleton("value"));

        // Build the WriteOptions using the builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addExcludedFields(excluded);
        WriteOptions options = builder.build();

        // Verify that the options contain the expected excluded fields
        Map<Class<?>, Collection<String>> result = options.getExcludedFields();
        assertNotNull("Excluded fields map should not be null", result);
        assertEquals("There should be two entries in the excluded fields map", 2, result.size());

        // The collections may be mutable copies, so we check contents, not identity
        assertThat("String class excluded fields", result.get(String.class),
                Matchers.containsInAnyOrder("value", "hash"));
        assertThat("Integer class excluded fields", result.get(Integer.class),
                Matchers.contains("value"));
    }
}
