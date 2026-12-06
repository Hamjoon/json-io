package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for the protected Resolver#setArrayElement method.
 */
public class Resolver_setArrayElement_15_SBTest {

    /**
     * Simple subclass exposing the protected setArrayElement method for testing.
     */
    private static class TestResolver extends Resolver {
        public void setArrayElementPublic(Object array, int index, Object element) {
            super.setArrayElement(array, index, element);
        }
    }

    @Test
    public void testSetArrayElement() {
        TestResolver resolver = new TestResolver();

        // Object[] – normal assignment
        Object[] objArr = new Object[2];
        resolver.setArrayElementPublic(objArr, 0, "hello");
        assertEquals("hello", objArr[0]);

        // int[] – numeric conversion and null handling
        int[] intArr = new int[2];
        resolver.setArrayElementPublic(intArr, 0, 42);
        assertEquals(42, intArr[0]);
        resolver.setArrayElementPublic(intArr, 1, null);
        assertEquals(0, intArr[1]);

        // boolean[] – Boolean handling
        boolean[] boolArr = new boolean[1];
        resolver.setArrayElementPublic(boolArr, 0, Boolean.TRUE);
        assertTrue(boolArr[0]);

        // char[] – Character, String and null handling
        char[] charArr = new char[3];
        resolver.setArrayElementPublic(charArr, 0, 'a');
        resolver.setArrayElementPublic(charArr, 1, "bc"); // should take first char
        resolver.setArrayElementPublic(charArr, 2, null);
        assertEquals('a', charArr[0]);
        assertEquals('b', charArr[1]);
        assertEquals('\0', charArr[2]);

        // Error case – incompatible type for primitive array
        try {
            resolver.setArrayElementPublic(intArr, 0, "not a number");
            fail("Expected IllegalArgumentException for incompatible element type");
        } catch (IllegalArgumentException e) {
            // Verify that the message mentions both the element type and the array type
            assertThat(e.getMessage(), Matchers.containsString("java.lang.String"));
            assertThat(e.getMessage(), Matchers.containsString("int[]"));
        }
    }
}
