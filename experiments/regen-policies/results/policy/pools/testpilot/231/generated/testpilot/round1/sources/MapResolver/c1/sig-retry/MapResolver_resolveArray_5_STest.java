package com.cedarsoftware.io;

import com.cedarsoftware.io.MapResolver;
import org.junit.Test;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class MapResolver_resolveArray_5_STest {

    /**
     * Subclass that exposes the protected {@code resolveArray} method for testing.
     * The {@link MapResolver} constructor requires three arguments
     * (ReadOptions, ReferenceTracker, Converter).  For the purpose of this
     * test we can safely pass {@code null} for each because {@code resolveArray}
     * does not depend on those fields.
     */
    private static class TestableMapResolver extends MapResolver {
        public TestableMapResolver() {
            super(null, null, null);   // MapResolver has no‑arg constructor – use nulls instead
        }

        public Object callResolveArray(Type suggestedType, List<Object> list) {
            return resolveArray(suggestedType, list);
        }
    }

    @Test
    public void testResolveArray() {
        TestableMapResolver resolver = new TestableMapResolver();

        // ---------- Test with a reference‑type array (String[]) ----------
        List<Object> stringList = new ArrayList<>();
        stringList.add("hello");
        stringList.add("world");

        Object stringResult = resolver.callResolveArray(String[].class, stringList);
        assertNotNull("Result should not be null", stringResult);
        assertTrue("Result should be an array", stringResult.getClass().isArray());
        assertEquals("Result should be a String[]", String[].class, stringResult.getClass());

        String[] stringArray = (String[]) stringResult;
        assertEquals("Array length should match list size", 2, stringArray.length);
        assertEquals("First element should match", "hello", stringArray[0]);
        assertEquals("Second element should match", "world", stringArray[1]);

        // ---------- Test with a primitive array (int[]) ----------
        List<Object> intList = new ArrayList<>();
        intList.add(1);
        intList.add(2);
        intList.add(3);

        Object intResult = resolver.callResolveArray(int[].class, intList);
        assertNotNull("Result should not be null", intResult);
        assertTrue("Result should be an array", intResult.getClass().isArray());
        assertEquals("Result should be an int[]", int[].class, intResult.getClass());

        int[] intArray = (int[]) intResult;
        assertArrayEquals("Primitive int array contents should match", new int[]{1, 2, 3}, intArray);
    }
}
