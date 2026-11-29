package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SingletonList#toArray(Object[])}.
 */
public class SingletonList_toArray_6_STest {

    @Test
    public void testToArray() {
        // Create a SingletonList containing a single String element.
        SingletonList<String> list = new SingletonList<>("hello");

        // --------------------------------------------------------------------
        // Case 1: supplied array is too small (length == 0).  The method must
        // allocate a new array of the correct runtime type and size 1.
        // --------------------------------------------------------------------
        String[] resultFromZeroLength = list.toArray(new String[0]);
        assertThat("A new array of length 1 should be returned", resultFromZeroLength.length, is(1));
        assertArrayEquals(new String[]{"hello"}, resultFromZeroLength);

        // --------------------------------------------------------------------
        // Case 2: supplied array is large enough (length > size).  The method
        // must store the element at index 0, set the element at index size to
        // null, and return the same array instance.
        // --------------------------------------------------------------------
        String[] bigArray = new String[2];
        bigArray[0] = "initial";
        bigArray[1] = "initial";
        String[] returnedArray = list.toArray(bigArray);
        assertSame("The original array should be returned when it is large enough", bigArray, returnedArray);
        assertThat("Element at index 0 must be the list element", returnedArray[0], is("hello"));
        assertNull("Element at index size (1) must be set to null", returnedArray[1]);

        // --------------------------------------------------------------------
        // Case 3: supplied array of an incompatible component type should
        // result in an ArrayStoreException, as per the contract of List.toArray(T[]).
        // --------------------------------------------------------------------
        Integer[] intArray = new Integer[1];
        try {
            // This should fail because the list holds Strings, not Integers.
            list.toArray(intArray);
            fail("Expected ArrayStoreException when passing an array of incompatible type");
        } catch (ArrayStoreException expected) {
            // expected path
        }
    }
}
