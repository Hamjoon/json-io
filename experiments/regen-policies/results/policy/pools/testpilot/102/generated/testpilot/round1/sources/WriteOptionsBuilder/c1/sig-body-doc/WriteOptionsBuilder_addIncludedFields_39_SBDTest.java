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
public class WriteOptionsBuilder_addIncludedFields_39_SBDTest {

    /** Simple dummy class used for testing field inclusion. */
    private static class Dummy {
        public String field1;
        public int field2;
    }

    @Test
    public void testAddIncludedFields() throws Exception {
        // Arrange: create a builder and a map of fields to include
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Map<Class<?>, Collection<String>> includeMap = new HashMap<>();
        includeMap.put(Dummy.class, Arrays.asList("field1", "field2"));

        // Act: add the included fields
        builder.addIncludedFields(includeMap);

        // Assert: the builder's internal included‑fields map contains the expected entry
        Field internalMapField = WriteOptionsBuilder.class.getDeclaredField("includedFields");
        internalMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Collection<String>> internalMap =
                (Map<Class<?>, Collection<String>>) internalMapField.get(builder);

        assertNotNull("Internal included‑fields map should not be null", internalMap);
        assertTrue("Internal map should contain Dummy.class as a key", internalMap.containsKey(Dummy.class));

        Collection<String> storedFields = internalMap.get(Dummy.class);
        assertThat("Stored field collection should match the supplied fields",
                storedFields, Matchers.containsInAnyOrder("field1", "field2"));
    }
}
