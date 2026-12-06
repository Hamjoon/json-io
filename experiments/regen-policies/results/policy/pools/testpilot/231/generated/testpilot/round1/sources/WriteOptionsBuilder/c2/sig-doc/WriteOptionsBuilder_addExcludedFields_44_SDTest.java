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

        // Obtain a builder instance (the library provides a static builder() factory method)
        WriteOptionsBuilder builder = WriteOptionsBuilder.builder();

        // Call the method under test and verify it returns the same builder (fluent API)
        WriteOptionsBuilder returned = builder.addExcludedFields(excluded);
        assertSame("addExcludedFields should return the same builder for chaining", builder, returned);

        // Build the WriteOptions and inspect the excluded fields map
        WriteOptions options = builder.build();
        Map<Class<?>, Collection<String>> result = options.getExcludedFields();

        // Verify the map is not null and contains the expected entry
        assertNotNull("Excluded fields map should not be null", result);
        assertTrue("Result should contain the String class key", result.containsKey(String.class));
        assertEquals("Excluded field list for String.class should match",
                Arrays.asList("value", "hash"), result.get(String.class));
    }
}
