package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addIncludedFields_37_STest {

    @Test
    public void testAddIncludedFields() {
        // Arrange – create a builder and a map of fields to include
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        Map<Class<?>, Collection<String>> originalMap = new HashMap<>();
        originalMap.put(String.class, Collections.singletonList("value"));
        originalMap.put(Date.class, Arrays.asList("time", "timezone"));

        // Act – add the map to the builder
        builder.addIncludedFields(originalMap);

        // Build the WriteOptions instance to inspect the stored configuration
        WriteOptions options = builder.build();

        // Assert – the options must contain a copy of the supplied map
        assertNotNull("WriteOptions instance should not be null", options);

        // Verify entries for String.class
        Collection<String> stringFields = options.getIncludedFields(String.class);
        assertNotNull("Included fields for String.class should not be null", stringFields);
        assertEquals(Collections.singletonList("value"), new ArrayList<>(stringFields));

        // Verify entries for Date.class
        Collection<String> dateFields = options.getIncludedFields(Date.class);
        assertNotNull("Included fields for Date.class should not be null", dateFields);
        assertEquals(Arrays.asList("time", "timezone"), new ArrayList<>(dateFields));

        // Verify that the builder made a defensive copy – mutating the original map must not affect the built options
        originalMap.put(Integer.class, Collections.singletonList("intValue"));
        assertNull("Builder should not reflect changes made to the original map after addIncludedFields",
                options.getIncludedFields(Integer.class));
    }
}
