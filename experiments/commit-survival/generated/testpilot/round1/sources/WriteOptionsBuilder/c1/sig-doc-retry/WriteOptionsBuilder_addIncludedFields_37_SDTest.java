package com.cedarsoftware.io;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Collection;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_addIncludedFields_37_SDTest {

    @Test
    public void testAddIncludedFields() {
        // Prepare a map of classes to the field names that should be included
        Map<Class<?>, Collection<String>> includeMap = new HashMap<>();
        includeMap.put(String.class, Arrays.asList("value", "hash"));
        includeMap.put(Integer.class, Collections.singleton("value"));

        // Build the WriteOptions using the builder.
        // The WriteOptionsBuilder does not have a static builder() method in this version,
        // so we instantiate it directly.
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addIncludedFields(includeMap);

        // Obtain the resulting WriteOptions instance
        WriteOptions options = builder.build();

        // Verify that the WriteOptions instance is not null
        assertNotNull("WriteOptions should not be null", options);

        // Verify that the included‑fields for each class match what we supplied
        Collection<String> stringFields = options.getIncludedFields(String.class);
        Collection<String> integerFields = options.getIncludedFields(Integer.class);

        assertNotNull("Included fields for String should not be null", stringFields);
        assertNotNull("Included fields for Integer should not be null", integerFields);

        assertEquals("String fields should match the supplied collection",
                Arrays.asList("value", "hash"), stringFields);
        assertEquals("Integer fields should match the supplied collection",
                Collections.singleton("value"), integerFields);

        // Additionally, verify that the map is a defensive copy (modifying the original
        // after building does not affect the WriteOptions instance)
        includeMap.put(Double.class, Collections.singleton("value"));
        assertNull("Modifying the original map after building should not affect WriteOptions",
                options.getIncludedFields(Double.class));
    }
}
