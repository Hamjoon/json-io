package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.util.*;
import java.lang.reflect.Field;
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
    public void testAddIncludedFields() throws Exception {
        // Arrange – create a builder and a map of fields to include
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        Map<Class<?>, Collection<String>> includeMap = new HashMap<>();
        includeMap.put(Dummy.class, Arrays.asList("a", "b"));

        // Act – add the map to the builder
        builder.addIncludedFields(includeMap);

        // Assert – the builder must have stored the supplied entries internally
        // The internal field is named "includedFields" in the current implementation.
        Field internalMapField = WriteOptionsBuilder.class.getDeclaredField("includedFields");
        internalMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Collection<String>> internalMap =
                (Map<Class<?>, Collection<String>>) internalMapField.get(builder);

        assertNotNull("Internal includedFields map should not be null", internalMap);
        assertTrue("Internal map should contain Dummy.class as a key", internalMap.containsKey(Dummy.class));

        Collection<String> storedFields = internalMap.get(Dummy.class);
        assertThat("Stored field collection should contain exactly the supplied names",
                storedFields, Matchers.containsInAnyOrder("a", "b"));
    }
}
