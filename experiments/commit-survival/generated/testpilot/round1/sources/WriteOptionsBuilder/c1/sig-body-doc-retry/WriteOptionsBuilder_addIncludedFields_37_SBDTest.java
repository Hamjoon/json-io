package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link WriteOptionsBuilder#addIncludedFields(Map)}.
 */
public class WriteOptionsBuilder_addIncludedFields_37_SBDTest {

    /** Simple POJO used for the test. */
    public static class Dummy {
        public int a;
        private String b;
    }

    @Test
    public void testAddIncludedFields() {
        // Arrange – create a builder and a map of fields to include
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        Map<Class<?>, Collection<String>> includeMap = new HashMap<>();
        includeMap.put(Dummy.class, Arrays.asList("a", "b"));

        // Act – add the map to the builder
        builder.addIncludedFields(includeMap);

        // Build the WriteOptions instance to inspect the stored configuration
        WriteOptions options = builder.build();

        // Assert – the builder must have stored the supplied entries internally
        Map<Class<?>, Collection<String>> internalMap = options.getIncludedFields();

        assertNotNull("Internal includedFields map should not be null", internalMap);
        assertTrue("Internal map should contain Dummy.class as a key", internalMap.containsKey(Dummy.class));

        Collection<String> storedFields = internalMap.get(Dummy.class);
        assertThat("Stored field collection should contain exactly the supplied names",
                storedFields, Matchers.containsInAnyOrder("a", "b"));
    }
}
