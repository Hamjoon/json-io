package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_toArray_6_STest {

    @Test
    public void testToArray() {
        // Create a SingletonSet containing a single String element.
        SingletonSet<String> set = new SingletonSet<>("hello");

        // 1) Pass an array whose length exactly matches the set size.
        String[] exactSize = new String[1];
        String[] resultExact = set.toArray(exactSize);
        // The same array instance should be returned and contain the element.
        assertSame("Array of exact size should be returned unchanged", exactSize, resultExact);
        assertEquals("Element should be placed at index 0", "hello", resultExact[0]);

        // 2) Pass an empty array – a new array of the correct runtime type must be allocated.
        String[] empty = new String[0];
        String[] resultEmpty = set.toArray(empty);
        // Must be a new array (different reference) with length 1 and the element inside.
        assertNotSame("Empty array should cause allocation of a new array", empty, resultEmpty);
        assertEquals("New array should have length 1", 1, resultEmpty.length);
        assertEquals("Element should be placed at index 0 of the new array", "hello", resultEmpty[0]);

        // 3) Pass an array larger than the set size – the element is stored and the
        //    element immediately after the last filled slot must be set to null.
        String[] larger = new String[2];
        larger[0] = "pre";
        larger[1] = "post";
        String[] resultLarger = set.toArray(larger);
        // The same array instance should be returned.
        assertSame("Larger array should be returned unchanged", larger, resultLarger);
        // First slot holds the singleton element, second slot is cleared to null.
        assertEquals("First slot should contain the singleton element", "hello", resultLarger[0]);
        assertNull("Slot after the last element must be set to null", resultLarger[1]);
    }
}
