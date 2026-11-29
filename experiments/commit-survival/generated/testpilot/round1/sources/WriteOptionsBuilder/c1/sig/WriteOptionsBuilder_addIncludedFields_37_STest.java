// Use this package and copy the imports your test needs.
package com.cedarsoftware.io;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#addIncludedFields(Map)}.
 */
public class WriteOptionsBuilder_addIncludedFields_37_STest {

    @Test
    public void testAddIncludedFields() throws Exception {
        // Prepare a map of classes to field name collections
        Map<Class<?>, Collection<String>> includeMap = new HashMap<>();
        includeMap.put(String.class, Arrays.asList("value"));
        includeMap.put(Integer.class, Arrays.asList("MAX_VALUE"));

        // Create a fresh builder and add the map
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addIncludedFields(includeMap);

        // The builder stores the map in a private field called "includedFields".
        // Use reflection to retrieve it and verify its contents.
        Field f = WriteOptionsBuilder.class.getDeclaredField("includedFields");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Collection<String>> stored = (Map<Class<?>, Collection<String>>) f.get(builder);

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
