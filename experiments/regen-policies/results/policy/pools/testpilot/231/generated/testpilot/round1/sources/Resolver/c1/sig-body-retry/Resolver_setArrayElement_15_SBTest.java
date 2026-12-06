package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class Resolver_setArrayElement_15_SBTest {

    /**
     * Subclass that makes the protected setArrayElement method accessible for testing
     * and provides dummy implementations for the abstract methods of {@link Resolver}.
     */
    private static class TestResolver extends Resolver {
        /** Expose the protected method for the test. */
        public void setArrayElementPublic(Object array, int index, Object element) {
            super.setArrayElement(array, index, element);
        }

        /** Dummy implementation – not used in this test. */
        @Override
        public Object resolveObject(Type type, Map<String, Object> map) {
            return null;
        }

        /** Dummy implementation – not used in this test. */
        @Override
        public Object resolveArray(Type type, List<Object> list) {
            return null;
        }
    }

    @Test
    public void testSetArrayElement() {
        TestResolver resolver = new TestResolver();

        // 1. Object[] – normal case
        Object[] objArray = new Object[2];
        resolver.setArrayElementPublic(objArray, 0, "hello");
        assertEquals("hello", objArray[0]);

        // 2. int[] – primitive handling with Number
        int[] intArray = new int[2];
        resolver.setArrayElementPublic(intArray, 1, Integer.valueOf(42));
        assertEquals(42, intArray[1]);

        // 3. boolean[] – primitive handling with Boolean
        boolean[] boolArray = new boolean[1];
        resolver.setArrayElementPublic(boolArray, 0, Boolean.TRUE);
        assertTrue(boolArray[0]);

        // 4. char[] – handling of Character, String and null
        char[] charArray = new char[1];
        resolver.setArrayElementPublic(charArray, 0, "Z");
        assertEquals('Z', charArray[0]);

        // 5. Error case – trying to store an incompatible type into a primitive array
        try {
            resolver.setArrayElementPublic(intArray, 0, "not a number");
            fail("Expected IllegalArgumentException when assigning incompatible type to int[]");
        } catch (IllegalArgumentException e) {
            // Verify that the message contains useful information
            assertTrue(e.getMessage().contains("Cannot set"));
            assertTrue(e.getMessage().contains("java.lang.String"));
            assertTrue(e.getMessage().contains("int[]"));
        }
    }
}
