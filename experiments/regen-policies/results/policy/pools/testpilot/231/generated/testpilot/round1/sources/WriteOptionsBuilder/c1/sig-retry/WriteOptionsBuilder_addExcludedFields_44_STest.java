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

        // Verify that the options contain the expected excluded fields for each class
        Collection<String> stringExcluded = options.getExcludedFields(String.class);
        assertNotNull("Excluded fields for String should not be null", stringExcluded);
        assertThat("String class excluded fields", stringExcluded,
                Matchers.containsInAnyOrder("value", "hash"));

        Collection<String> integerExcluded = options.getExcludedFields(Integer.class);
        assertNotNull("Excluded fields for Integer should not be null", integerExcluded);
        assertThat("Integer class excluded fields", integerExcluded,
                Matchers.contains("value"));
    }
}
