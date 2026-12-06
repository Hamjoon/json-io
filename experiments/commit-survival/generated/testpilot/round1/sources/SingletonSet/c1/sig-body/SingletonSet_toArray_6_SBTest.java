package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_toArray_6_SBTest {

    @Test
    public void testToArray() {
        // ---------- Test with a populated SingletonSet ----------
        SingletonSet<String> set = new SingletonSet<>("hello");

        // Case 1: array length > 0 (exact size)
        String[] arrExact = new String[1];
        String[] resultExact = set.toArray(arrExact);
        assertSame("Returned array should be the same instance when length > 0", arrExact, resultExact);
        assertEquals("Element should be placed at index 0", "hello", resultExact[0]);

        // Case 2: array length > 1 (extra space should be null‑terminated)
        String[] arrLarge = new String[2];
        String[] resultLarge = set.toArray(arrLarge);
        assertSame("Returned array should be the same instance when length > 0", arrLarge, resultLarge);
        assertEquals("Element should be placed at index 0", "hello", resultLarge[0]);
        assertNull("Second element should be null‑terminated", resultLarge[1]);

        // Case 3: array length == 0 (new array should be allocated)
        String[] arrZero = new String[0];
        String[] resultZero = set.toArray(arrZero);
        assertNotSame("A new array should be allocated when input length is 0", arrZero, resultZero);
        assertEquals("New array should have length 1", 1, resultZero.length);
        assertEquals("Element should be placed at index 0 of the new array", "hello", resultZero[0]);

        // ---------- Test with an uninitialized (empty) SingletonSet ----------
        SingletonSet<String> emptySet = new SingletonSet<>();
        String[] emptyArr = new String[2];
        String[] resultEmpty = emptySet.toArray(emptyArr);
        assertSame("When element is UNINITIALIZED, the original array should be returned unchanged", emptyArr, resultEmpty);
        assertNull("First slot should remain null", resultEmpty[0]);
        assertNull("Second slot should remain null", resultEmpty[1]);
    }
}
