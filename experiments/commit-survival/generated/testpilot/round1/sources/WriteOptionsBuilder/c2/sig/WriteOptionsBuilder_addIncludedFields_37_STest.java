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
        Map<Class<?>, Collection<String>> included = options.getIncludedFields();
        assertNotNull("Included fields map should not be null", included);
        assertEquals("Map should contain exactly the entries that were added", originalMap.size(), included.size());
        assertTrue("Map should contain String.class entry", included.containsKey(String.class));
        assertTrue("Map should contain Date.class entry", included.containsKey(Date.class));
        assertEquals(Collections.singletonList("value"), new ArrayList<>(included.get(String.class)));
        assertEquals(Arrays.asList("time", "timezone"), new ArrayList<>(included.get(Date.class)));

        // Verify that the builder made a defensive copy – mutating the original map must not affect the built options
        originalMap.put(Integer.class, Collections.singletonList("intValue"));
        assertFalse("Builder should not reflect changes made to the original map after addIncludedFields",
                included.containsKey(Integer.class));
    }
}
