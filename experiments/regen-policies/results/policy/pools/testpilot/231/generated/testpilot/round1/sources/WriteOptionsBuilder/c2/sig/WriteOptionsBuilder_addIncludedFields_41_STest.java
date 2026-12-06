package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import java.util.Map;
import java.util.HashMap;
import java.util.Collection;
import java.util.Arrays;
import java.util.ArrayList;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_addIncludedFields_41_STest {

    @Test
    public void testAddIncludedFields() {
        // Prepare a map of class -> field names to include
        Map<Class<?>, Collection<String>> includeMap = new HashMap<>();
        includeMap.put(String.class, Arrays.asList("value", "hash"));

        // Build options using the builder and add the include map
        WriteOptionsBuilder builder = WriteOptionsBuilder.builder();
        builder.addIncludedFields(includeMap);

        // Build the final WriteOptions instance
        WriteOptions options = builder.build();

        // Verify that the included fields map is present and correct
        Map<Class<?>, Collection<String>> resultMap = options.getIncludedFields();
        assertNotNull("Included fields map should not be null", resultMap);
        assertTrue("Result map should contain entry for String.class", resultMap.containsKey(String.class));

        // The stored collection may be an unmodifiable view; compare contents irrespective of concrete type
        Collection<String> storedFields = resultMap.get(String.class);
        assertNotNull("Stored field collection should not be null", storedFields);
        assertEquals("Stored field collection should have the same size",
                     includeMap.get(String.class).size(),
                     storedFields.size());

        // Ensure the exact field names are present
        assertThat(new ArrayList<>(storedFields), Matchers.containsInAnyOrder("value", "hash"));
    }
}
