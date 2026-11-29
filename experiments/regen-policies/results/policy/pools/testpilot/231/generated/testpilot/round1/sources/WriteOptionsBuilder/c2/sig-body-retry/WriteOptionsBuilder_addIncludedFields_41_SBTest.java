package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_addIncludedFields_41_SBTest {

    @Test
    public void testAddIncludedFields() throws Exception {
        // Arrange – create a builder and a map of class‑to‑field collections
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        Map<Class<?>, Collection<String>> includeMap = new HashMap<>();
        includeMap.put(String.class, Arrays.asList("value"));
        includeMap.put(Integer.class, new HashSet<>(Arrays.asList("MAX_VALUE", "MIN_VALUE")));

        // Act – invoke the method under test
        WriteOptionsBuilder returned = builder.addIncludedFields(includeMap);

        // Assert – the method returns the same builder (fluent API)
        assertSame("addIncludedFields should return the same builder instance", builder, returned);

        // -----------------------------------------------------------------
        // The WriteOptionsBuilder does not store the map directly; it delegates
        // to an internal WriteOptions instance.  First obtain that instance,
        // then read its private 'includedFields' map.
        // -----------------------------------------------------------------
        // 1. Get the private WriteOptions field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object writeOptions = optionsField.get(builder);

        // 2. Get the private 'includedFields' map inside the WriteOptions object
        Field includedField = writeOptions.getClass().getDeclaredField("includedFields");
        includedField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Collection<String>> internalMap =
                (Map<Class<?>, Collection<String>>) includedField.get(writeOptions);

        // Verify that the internal map now contains the expected entries
        assertEquals("There should be two classes in the included fields map", 2, internalMap.size());
        assertTrue("String.class should be present", internalMap.containsKey(String.class));
        assertTrue("Integer.class should be present", internalMap.containsKey(Integer.class));

        // Verify the collections of field names for each class
        assertThat("String fields should match", internalMap.get(String.class), containsInAnyOrder("value"));
        assertThat("Integer fields should match", internalMap.get(Integer.class),
                containsInAnyOrder("MAX_VALUE", "MIN_VALUE"));
    }
}
