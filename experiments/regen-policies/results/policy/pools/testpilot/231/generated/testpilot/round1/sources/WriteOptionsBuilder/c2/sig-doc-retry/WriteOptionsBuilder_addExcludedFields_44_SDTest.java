package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_addExcludedFields_44_SDTest {

    @Test
    public void testAddExcludedFields() {
        // Prepare a map of excluded field names
        Map<Class<?>, Collection<String>> excluded = new HashMap<>();
        excluded.put(String.class, Arrays.asList("value", "hash"));

        // Obtain a builder instance (the library provides a public constructor)
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Call the method under test and verify it returns the same builder (fluent API)
        WriteOptionsBuilder returned = builder.addExcludedFields(excluded);
        assertSame("addExcludedFields should return the same builder for chaining", builder, returned);

        // Build the WriteOptions and inspect the excluded fields for the String class
        WriteOptions options = builder.build();
        Collection<String> result = options.getExcludedFields(String.class);

        // Verify the collection is not null and contains the expected entries
        assertNotNull("Excluded fields collection should not be null", result);
        assertEquals("Excluded field list for String.class should match",
                Arrays.asList("value", "hash"), result);
    }
}
