package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addExcludedFields_44_SDTest {

    @Test
    public void testAddExcludedFields() throws Exception {
        // Prepare first map of excluded fields
        Map<Class<?>, Collection<String>> first = new HashMap<>();
        first.put(String.class, Arrays.asList("value", "hash"));
        first.put(Integer.class, Collections.singleton("value"));

        // Build options with the first map
        // The static builder() method no longer exists; use the public constructor instead.
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                                          .addExcludedFields(first);

        // Verify internal state after first addition
        Map<Class<?>, Collection<String>> internal = getExcludedFieldsMap(builder);
        assertEquals("First map should be stored unchanged", 2, internal.size());
        assertTrue(internal.containsKey(String.class));
        assertTrue(internal.containsKey(Integer.class));
        assertThat(internal.get(String.class), org.hamcrest.Matchers.containsInAnyOrder("value", "hash"));
        assertThat(internal.get(Integer.class), org.hamcrest.Matchers.contains("value"));

        // Prepare a second map that overlaps with the first class and adds a new class
        Map<Class<?>, Collection<String>> second = new HashMap<>();
        second.put(String.class, Collections.singleton("bytes")); // new field for String
        second.put(Double.class, Collections.singleton("nan"));   // brand‑new class

        // Add the second map
        builder.addExcludedFields(second);

        // Verify that the map was merged correctly
        internal = getExcludedFieldsMap(builder);
        assertEquals("After merging there should be three classes", 3, internal.size());

        // String.class should now contain all three field names (union of both maps)
        Collection<String> stringFields = internal.get(String.class);
        assertThat(stringFields, org.hamcrest.Matchers.containsInAnyOrder("value", "hash", "bytes"));

        // Integer.class should be unchanged
        assertThat(internal.get(Integer.class), org.hamcrest.Matchers.contains("value"));

        // Double.class should be present with its single field
        assertThat(internal.get(Double.class), org.hamcrest.Matchers.contains("nan"));
    }

    /**
     * Uses reflection to obtain the private {@code excludedFields} map from a WriteOptionsBuilder instance.
     */
    @SuppressWarnings("unchecked")
    private Map<Class<?>, Collection<String>> getExcludedFieldsMap(WriteOptionsBuilder builder) throws Exception {
        Field f = WriteOptionsBuilder.class.getDeclaredField("excludedFields");
        f.setAccessible(true);
        return (Map<Class<?>, Collection<String>>) f.get(builder);
    }
}
