package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Type;
import java.util.List;

import static org.junit.Assert.*;

public class Resolver_setArrayElement_15_SBTest {

    /** Simple subclass exposing the protected method for testing. */
    private static class TestResolver extends Resolver {
        void set(Object array, int index, Object element) {
            super.setArrayElement(array, index, element);
        }

        // Resolver has an abstract resolveArray method that must be implemented.
        @Override
        public Object resolveArray(Type type, List<Object> path) {
            // This test does not rely on custom array resolution, so a no‑op implementation is sufficient.
            return null;
        }
    }

    @Test
    public void testSetArrayElement() {
        TestResolver resolver = new TestResolver();

        // ----- Object[] -----
        Object[] objArray = new Object[2];
        resolver.set(objArray, 0, "hello");
        resolver.set(objArray, 1, 123);
        assertEquals("hello", objArray[0]);
        assertEquals(123, objArray[1]);

        // ----- int[] -----
        int[] intArray = new int[3];
        resolver.set(intArray, 0, 42);          // boxed Integer
        resolver.set(intArray, 1, null);        // null -> 0
        resolver.set(intArray, 2, 7L);          // boxed Long
        assertArrayEquals(new int[]{42, 0, 7}, intArray);

        // ----- boolean[] -----
        boolean[] boolArray = new boolean[2];
        resolver.set(boolArray, 0, Boolean.TRUE);
        resolver.set(boolArray, 1, null);       // null -> false
        assertArrayEquals(new boolean[]{true, false}, boolArray);

        // ----- char[] -----
        char[] charArray = new char[3];
        resolver.set(charArray, 0, 'x');
        resolver.set(charArray, 1, "yz");       // first char of string
        resolver.set(charArray, 2, null);       // null -> '\0'
        assertArrayEquals(new char[]{'x', 'y', '\0'}, charArray);

        // ----- double[] -----
        double[] dblArray = new double[2];
        resolver.set(dblArray, 0, 3.14);
        resolver.set(dblArray, 1, null);        // null -> 0.0
        assertArrayEquals(new double[]{3.14, 0.0}, dblArray, 0.0);

        // ----- error handling: type mismatch -----
        try {
            resolver.set(intArray, 0, "not a number");
            fail("Expected IllegalArgumentException for type mismatch");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("java.lang.String"));
            assertTrue(e.getMessage().contains("int[]"));
        }

        // ----- error handling: ArrayStoreException on Object[] -----
        Integer[] intObjArray = new Integer[1];
        try {
            resolver.set(intObjArray, 0, "string");
            fail("Expected IllegalArgumentException due to ArrayStoreException");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("java.lang.String"));
            assertTrue(e.getMessage().contains("java.lang.Integer[]"));
        }
    }
}
