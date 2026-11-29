package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Resolver_setArrayElement_15_SBTest {

    /**
     * Subclass that makes the protected setArrayElement method visible for testing.
     * It also provides dummy implementations for the abstract methods of {@link Resolver}
     * so that the class can be instantiated.
     */
    private static class TestResolver extends Resolver {
        // ----------------------------------------------------------------------
        // Dummy implementations of the abstract methods required by Resolver.
        // ----------------------------------------------------------------------
        @Override
        public Object resolveArray(Type type, List<Object> array) {
            // For the purpose of these tests we never need actual resolution logic.
            // Returning null is sufficient.
            return null;
        }

        @Override
        public Object resolveObject(Type type, Map<String, Object> map) {
            // For the purpose of these tests we never need actual resolution logic.
            // Returning null is sufficient.
            return null;
        }

        // ----------------------------------------------------------------------
        // Expose the protected setArrayElement method for testing.
        // ----------------------------------------------------------------------
        public void setArrayElementPublic(Object array, int index, Object element) {
            super.setArrayElement(array, index, element);
        }
    }

    @Test
    public void testSetArrayElement() {
        TestResolver resolver = new TestResolver();

        // Object[] – normal assignment and null handling
        Object[] objArray = new Object[2];
        resolver.setArrayElementPublic(objArray, 0, "hello");
        resolver.setArrayElementPublic(objArray, 1, null);
        assertEquals("hello", objArray[0]);
        assertNull(objArray[1]);

        // int[] – numeric conversion and null → 0
        int[] intArray = new int[2];
        resolver.setArrayElementPublic(intArray, 0, 123);
        resolver.setArrayElementPublic(intArray, 1, null);
        assertEquals(123, intArray[0]);
        assertEquals(0, intArray[1]);

        // long[] – numeric conversion
        long[] longArray = new long[1];
        resolver.setArrayElementPublic(longArray, 0, 9876543210L);
        assertEquals(9876543210L, longArray[0]);

        // double[] – numeric conversion
        double[] doubleArray = new double[1];
        resolver.setArrayElementPublic(doubleArray, 0, 3.14);
        assertEquals(3.14, doubleArray[0], 0.000001);

        // boolean[] – true/false handling
        boolean[] boolArray = new boolean[2];
        resolver.setArrayElementPublic(boolArray, 0, Boolean.TRUE);
        resolver.setArrayElementPublic(boolArray, 1, null);
        assertTrue(boolArray[0]);
        assertFalse(boolArray[1]);

        // char[] – character, string and null handling
        char[] charArray = new char[3];
        resolver.setArrayElementPublic(charArray, 0, 'z');
        resolver.setArrayElementPublic(charArray, 1, "abc");
        resolver.setArrayElementPublic(charArray, 2, null);
        assertEquals('z', charArray[0]);
        assertEquals('a', charArray[1]); // first char of the string
        assertEquals('\0', charArray[2]);

        // byte[] – numeric conversion and null → 0
        byte[] byteArray = new byte[1];
        resolver.setArrayElementPublic(byteArray, 0, (byte) 7);
        assertEquals((byte) 7, byteArray[0]);

        // short[] – numeric conversion
        short[] shortArray = new short[1];
        resolver.setArrayElementPublic(shortArray, 0, (short) 32000);
        assertEquals((short) 32000, shortArray[0]);

        // float[] – numeric conversion
        float[] floatArray = new float[1];
        resolver.setArrayElementPublic(floatArray, 0, 2.5f);
        assertEquals(2.5f, floatArray[0], 0.00001f);

        // Verify that an illegal type assignment throws IllegalArgumentException
        int[] primitiveIntArray = new int[1];
        try {
            resolver.setArrayElementPublic(primitiveIntArray, 0, "not a number");
            fail("Expected IllegalArgumentException for incompatible element type");
        } catch (IllegalArgumentException e) {
            // Expected – verify message contains useful information
            assertThat(e.getMessage(), allOf(
                    containsString("Cannot set"),
                    containsString("java.lang.String"),
                    containsString("int[]"),
                    containsString("index 0")
            ));
        }

        // Verify that setting a primitive array with a mismatched wrapper type also fails
        try {
            resolver.setArrayElementPublic(primitiveIntArray, 0, Boolean.TRUE);
            fail("Expected IllegalArgumentException for Boolean into int[]");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("java.lang.Boolean"));
        }
    }
}
