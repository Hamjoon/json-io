package com.cedarsoftware.io;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addIncludedFields_41_STest {

    @Test
    public void testAddIncludedFields() {
        // Prepare a map of class → field names
        Map<Class<?>, Collection<String>> included = new HashMap<>();
        included.put(String.class, Arrays.asList("value"));
        included.put(Integer.class, new HashSet<>(Arrays.asList("intValue")));

        // Create the builder and invoke the method under test
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.addIncludedFields(included);

        // The builder should be returned for fluent chaining
        assertSame("addIncludedFields should return the same builder instance", builder, returned);

        // Build the WriteOptions instance and verify that the included fields were stored correctly
        WriteOptions options = builder.build();

        // The WriteOptions class exposes the stored map via a getter (getIncludedFields)
        Map<Class<?>, Collection<String>> stored = options.getIncludedFields();

        assertNotNull("The internal includedFields map must not be null", stored);
        assertEquals("The stored includedFields map should match the supplied map", included, stored);
    }
}
