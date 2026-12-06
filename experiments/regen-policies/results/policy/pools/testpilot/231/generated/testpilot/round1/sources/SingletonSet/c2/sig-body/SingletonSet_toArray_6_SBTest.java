package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_toArray_6_SBTest {

    @Test
    public void testToArray() {
        // Create a SingletonSet containing a single element.
        SingletonSet<String> set = new SingletonSet<>("foo");

        // 1. Pass an array whose length is exactly 1.
        String[] arraySizeOne = new String[1];
        String[] returnedOne = set.toArray(arraySizeOne);
        // The method should return the same array instance.
        assertSame("Returned array should be the same instance when length >= 1", arraySizeOne, returnedOne);
        // The element must be stored at index 0.
        assertEquals("Element should be placed at index 0", "foo", arraySizeOne[0]);

        // 2. Pass an array whose length is greater than 1.
        String[] arraySizeTwo = new String[2];
        set.toArray(arraySizeTwo);
        // Index 0 holds the element, index 1 must be set to null.
        assertEquals("Element should be placed at index 0", "foo", arraySizeTwo[0]);
        assertNull("Index 1 should be null when array length > 1", arraySizeTwo[1]);

        // 3. Pass an empty array (length == 0).
        String[] emptyArray = new String[0];
        String[] newArray = set.toArray(emptyArray);
        // A new array of length 1 should be created and returned.
        assertNotSame("A new array should be created when the supplied array is empty", emptyArray, newArray);
        assertEquals("New array should have length 1", 1, newArray.length);
        assertEquals("New array should contain the element at index 0", "foo", newArray[0]);
    }
}
