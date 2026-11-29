package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addIncludedFields_39_STest {

    @Test
    public void testAddIncludedFields() throws Exception {
        // Arrange – create a map of classes to field name collections
        Map<Class<?>, Collection<String>> includeMap = new HashMap<>();

        // Dummy classes for the test
        class DummyOne { public int a; public String b; }
        class DummyTwo { public double x; public boolean y; }

        includeMap.put(DummyOne.class, Arrays.asList("a", "b"));
        includeMap.put(DummyTwo.class, new HashSet<>(Collections.singletonList("x")));

        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – invoke the method under test
        WriteOptionsBuilder returned = builder.addIncludedFields(includeMap);

        // Assert – the method should be fluent (return the same builder)
        assertSame("addIncludedFields should return the same builder instance", builder, returned);

        // Build the WriteOptions instance so we can inspect the stored configuration
        WriteOptions options = builder.build();

        // Try to obtain the included‑fields map via a public accessor first
        Map<Class<?>, Collection<String>> internalMap;
        try {
            Method getter = WriteOptions.class.getMethod("getIncludedFields");
            //noinspection unchecked
            internalMap = (Map<Class<?>, Collection<String>>) getter.invoke(options);
        } catch (NoSuchMethodException e) {
            // Fall back to reflection on the private field (the name may differ between versions)
            Field field = null;
            for (String possibleName : new String[]{"includedFields", "includedFieldsMap", "includedFieldsSet"}) {
                try {
                    field = WriteOptions.class.getDeclaredField(possibleName);
                    field.setAccessible(true);
                    break;
                } catch (NoSuchFieldException ignored) {
                }
            }
            assertNotNull("Could not locate the internal included‑fields storage in WriteOptions", field);
            //noinspection unchecked
            internalMap = (Map<Class<?>, Collection<String>>) field.get(options);
        }

        // Verify that the builder stored the expected data (content equality – the builder may copy the map)
        assertEquals("The internal map should contain the correct number of entries", 2, internalMap.size());
        assertTrue("Should contain DummyOne entry", internalMap.containsKey(DummyOne.class));
        assertTrue("Should contain DummyTwo entry", internalMap.containsKey(DummyTwo.class));

        // Normalise the collections to a predictable type for comparison
        Collection<String> dummyOneFields = new ArrayList<>(internalMap.get(DummyOne.class));
        Collection<String> dummyTwoFields = new HashSet<>(internalMap.get(DummyTwo.class));

        assertEquals("DummyOne fields should match", Arrays.asList("a", "b"), new ArrayList<>(dummyOneFields));
        assertEquals("DummyTwo fields should match", new HashSet<>(Collections.singletonList("x")), new HashSet<>(dummyTwoFields));
    }
}
