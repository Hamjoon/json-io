package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SingletonList_toArray_6_SBTest {

    @Test
    public void testToArray() {
        // 1. Empty SingletonList (element == UNINITIALIZED) with a pre‑sized array
        SingletonList<String> emptyList = new SingletonList<>();
        String[] preSizedEmpty = new String[2];
        String[] resultEmpty = emptyList.toArray(preSizedEmpty);
        // should return the same array instance and set first element to null
        assertSame("Empty list should return the supplied array", preSizedEmpty, resultEmpty);
        assertNull("First element must be null for an uninitialized list", resultEmpty[0]);

        // 2. SingletonList with a real element, supplied array length == 0
        SingletonList<String> singleton = new SingletonList<>();
        singleton.add("hello");
        String[] zeroLength = new String[0];
        String[] resultZero = singleton.toArray(zeroLength);
        // should create a new array of size 1 containing the element
        assertNotSame("Zero‑length array should cause a new array to be created", zeroLength, resultZero);
        assertEquals("New array must have length 1", 1, resultZero.length);
        assertEquals("Element must be copied into the new array", "hello", resultZero[0]);

        // 3. SingletonList with a real element, supplied array length >= 1
        String[] preSized = new String[2];
        String[] resultPreSized = singleton.toArray(preSized);
        // should reuse the supplied array, place element at index 0 and null at index 1
        assertSame("Should reuse the supplied array when it has room", preSized, resultPreSized);
        assertEquals("First slot must contain the list element", "hello", resultPreSized[0]);
        assertNull("Second slot must be set to null when array is larger than needed", resultPreSized[1]);
    }
}
