package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_addIncludedFields_37_SDTest {

    @Test
    public void testAddIncludedFields() {
        // Prepare a map of classes to the field names that should be included
        Map<Class<?>, java.util.Collection<String>> includeMap = new HashMap<>();
        includeMap.put(String.class, Arrays.asList("value", "hash"));
        includeMap.put(Integer.class, Collections.singleton("value"));

        // Build the WriteOptions using the builder
        WriteOptionsBuilder builder = WriteOptionsBuilder.builder()
                .addIncludedFields(includeMap);

        // Obtain the resulting WriteOptions instance
        WriteOptions options = builder.build();

        // Verify that the included‑fields map inside WriteOptions matches the one we supplied
        assertNotNull("WriteOptions should not be null", options);
        assertNotNull("Included fields map should not be null", options.getIncludedFields());

        // The map returned by WriteOptions should be equal (by content) to the original map
        assertEquals("The included fields map should match the one supplied to the builder",
                includeMap, options.getIncludedFields());

        // Additionally, verify that the map is a defensive copy (modifying the original does not affect the builder)
        includeMap.put(Double.class, Collections.singleton("value"));
        assertFalse("Modifying the original map after building should not affect WriteOptions",
                options.getIncludedFields().containsKey(Double.class));
    }
}
