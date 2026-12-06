package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_toArray_6_SBTest {

    @Test
    public void testToArray() {
        // Create a SingletonSet containing a single element.
        SingletonSet<String> set = new SingletonSet<>("hello");

        // 1) Passing an array of length 0 should cause a new array of length 1 to be created.
        String[] resultZero = set.toArray(new String[0]);
        assertEquals("Result array should have length 1", 1, resultZero.length);
        assertEquals("Element should be copied into the new array", "hello", resultZero[0]);

        // 2) Passing an array of exact size 1 should fill the array and return the same instance.
        String[] suppliedOne = new String[1];
        String[] resultOne = set.toArray(suppliedOne);
        assertSame("Should return the supplied array when it has length 1", suppliedOne, resultOne);
        assertEquals("Element should be placed at index 0", "hello", resultOne[0]);

        // 3) Passing an array larger than needed should store the element at index 0,
        //    set the next element to null, and return the same array instance.
        String[] suppliedMany = new String[3];
        String[] resultMany = set.toArray(suppliedMany);
        assertSame("Should return the supplied array when it has length > 1", suppliedMany, resultMany);
        assertEquals("Element should be placed at index 0", "hello", resultMany[0]);
        assertNull("Index 1 should be set to null to mark the end of the collection", resultMany[1]);
    }
}
