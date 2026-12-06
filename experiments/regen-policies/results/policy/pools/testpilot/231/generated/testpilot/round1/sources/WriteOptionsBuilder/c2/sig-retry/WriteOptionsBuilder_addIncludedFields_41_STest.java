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
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;

/**
 * Fixed test for {@link WriteOptionsBuilder#addIncludedFields(java.util.Map)}.
 *
 * The original test failed because:
 * <ul>
 *   <li>WriteOptionsBuilder does not expose a static {@code builder()} method.</li>
 *   <li>{@code WriteOptions#getIncludedFields()} requires a {@code Class<?>} argument.</li>
 *   <li>Hamcrest {@code Matchers} was not imported.</li>
 * </ul>
 * The test now uses the public constructor of {@code WriteOptionsBuilder},
 * queries the included fields via {@code WriteOptions#getIncludedFields(Class<?>)},
 * and imports the necessary Hamcrest classes.
 */
public class WriteOptionsBuilder_addIncludedFields_41_STest {

    @Test
    public void testAddIncludedFields() {
        // Prepare a map of class -> field names to include
        Map<Class<?>, Collection<String>> includeMap = new HashMap<>();
        includeMap.put(String.class, Arrays.asList("value", "hash"));

        // Build options using the builder and add the include map
        WriteOptionsBuilder builder = new WriteOptionsBuilder();   // use public ctor
        builder.addIncludedFields(includeMap);

        // Build the final WriteOptions instance
        WriteOptions options = builder.build();

        // Verify that the included fields for String.class are present and correct
        Collection<String> storedFields = options.getIncludedFields(String.class);
        assertNotNull("Stored field collection should not be null", storedFields);
        assertEquals("Stored field collection should have the same size",
                     includeMap.get(String.class).size(),
                     storedFields.size());

        // Ensure the exact field names are present (order‑independent)
        assertThat(new ArrayList<>(storedFields),
                   Matchers.containsInAnyOrder("value", "hash"));
    }
}
