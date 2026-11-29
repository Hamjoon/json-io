package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link WriteOptionsBuilder#addExcludedFields(Map)}.
 */
public class WriteOptionsBuilder_addExcludedFields_40_SDTest {

    @Test
    public void testAddExcludedFields() throws Exception {
        // Prepare a map of excluded field names
        Map<Class<?>, Collection<String>> excluded = new HashMap<>();
        excluded.put(String.class, Arrays.asList("value", "count"));
        excluded.put(Integer.class, Arrays.asList("MAX_VALUE"));

        // Create a fresh builder and add the excluded fields
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addExcludedFields(excluded);

        // Build the WriteOptions instance that actually holds the configuration
        WriteOptions options = builder.build();

        // Use reflection to obtain the internal map that stores the excluded fields
        Field field = WriteOptions.class.getDeclaredField("excludedFields");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Collection<String>> internalMap =
                (Map<Class<?>, Collection<String>>) field.get(options);

        // Verify that the internal map is not null and contains the expected entries
        assertNotNull("The internal excludedFields map should not be null", internalMap);
        assertTrue("The internal map should contain String.class", internalMap.containsKey(String.class));
        assertTrue("The internal map should contain Integer.class", internalMap.containsKey(Integer.class));

        // Verify the collections for each class
        Collection<String> stringFields = internalMap.get(String.class);
        Collection<String> integerFields = internalMap.get(Integer.class);

        assertThat("String.class excluded fields should match",
                stringFields, Matchers.containsInAnyOrder("value", "count"));
        assertThat("Integer.class excluded fields should match",
                integerFields, Matchers.containsInAnyOrder("MAX_VALUE"));
    }
}
