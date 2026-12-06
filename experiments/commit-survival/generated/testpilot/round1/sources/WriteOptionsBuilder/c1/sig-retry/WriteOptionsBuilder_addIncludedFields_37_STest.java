package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.*;

public class WriteOptionsBuilder_addIncludedFields_37_STest {

    @Test
    public void testAddIncludedFields() {
        // Prepare a map of classes to field name collections
        Map<Class<?>, Collection<String>> includeMap = new HashMap<>();
        includeMap.put(String.class, Arrays.asList("value"));
        includeMap.put(Integer.class, Arrays.asList("MAX_VALUE"));

        // Create a fresh builder and add the map
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addIncludedFields(includeMap);

        // Use the public accessor to obtain the stored map
        Map<Class<?>, Collection<String>> stored = builder.getIncludedFields();

        // Verify that the stored map matches what we supplied
        assertNotNull("The stored includedFields map should not be null", stored);
        assertEquals("The stored map should contain exactly two entries", 2, stored.size());

        // Verify each entry's collection contents (order is not important)
        assertThat("String.class entry should contain the field 'value'",
                stored.get(String.class), Matchers.containsInAnyOrder("value"));
        assertThat("Integer.class entry should contain the field 'MAX_VALUE'",
                stored.get(Integer.class), Matchers.containsInAnyOrder("MAX_VALUE"));
    }
}
