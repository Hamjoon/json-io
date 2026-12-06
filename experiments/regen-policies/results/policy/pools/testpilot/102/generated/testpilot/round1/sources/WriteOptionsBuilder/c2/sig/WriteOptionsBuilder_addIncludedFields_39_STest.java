package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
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

        // Assert – the internal state must contain the exact map we supplied
        Field field = WriteOptionsBuilder.class.getDeclaredField("includedFields");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Collection<String>> internalMap = (Map<Class<?>, Collection<String>>) field.get(builder);

        // The internal map should be the same instance we passed (the builder does not copy it)
        assertSame("The internal includedFields map should be the same instance supplied", includeMap, internalMap);

        // Verify that the content matches what we expect
        assertEquals("The internal map should contain the correct number of entries", 2, internalMap.size());
        assertTrue("Should contain DummyOne entry", internalMap.containsKey(DummyOne.class));
        assertTrue("Should contain DummyTwo entry", internalMap.containsKey(DummyTwo.class));
        assertEquals(Arrays.asList("a", "b"), new ArrayList<>(internalMap.get(DummyOne.class)));
        assertEquals(new HashSet<>(Collections.singletonList("x")), new HashSet<>(internalMap.get(DummyTwo.class)));
    }
}
