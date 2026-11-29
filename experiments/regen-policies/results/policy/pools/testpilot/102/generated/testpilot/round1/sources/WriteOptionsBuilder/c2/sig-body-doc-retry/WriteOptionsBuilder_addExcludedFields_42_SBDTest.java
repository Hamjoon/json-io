package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Collection;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;

/**
 * Test that {@link WriteOptionsBuilder#addExcludedFields(Map)} correctly stores the supplied
 * class‑to‑field mappings. The internal map lives inside the {@link WriteOptions} instance
 * produced by {@link WriteOptionsBuilder#build()}, not directly in the builder, so the test
 * now inspects the built {@code WriteOptions} object via reflection.
 */
public class WriteOptionsBuilder_addExcludedFields_42_SBDTest {

    @Test
    public void testAddExcludedFields() throws Exception {
        // Arrange: create a fresh builder and a map of excluded fields
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        Map<Class<?>, Collection<String>> excludedMap = new HashMap<>();
        excludedMap.put(String.class, Arrays.asList("value", "hash"));
        excludedMap.put(Integer.class, Collections.singleton("value"));

        // Act: add the map to the builder and build the WriteOptions instance
        builder.addExcludedFields(excludedMap);
        WriteOptions options = builder.build();

        // Assert: the WriteOptions internal excluded‑fields map reflects the added entries
        Field field = WriteOptions.class.getDeclaredField("excludedFields");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Collection<String>> internalMap =
                (Map<Class<?>, Collection<String>>) field.get(options);

        assertNotNull("Internal excluded‑fields map should not be null", internalMap);
        assertEquals("Internal map should contain two class entries", 2, internalMap.size());

        assertTrue("Map should contain entry for String.class", internalMap.containsKey(String.class));
        assertTrue("Map should contain entry for Integer.class", internalMap.containsKey(Integer.class));

        // The collections may be stored as mutable copies; verify contents regardless of order
        assertThat("String.class excluded fields",
                internalMap.get(String.class), Matchers.containsInAnyOrder("value", "hash"));
        assertThat("Integer.class excluded fields",
                internalMap.get(Integer.class), Matchers.contains("value"));
    }
}
