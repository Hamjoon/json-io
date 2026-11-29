package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_toArray_5_SBTest {

    @Test
    public void testToArray() {
        // Test the empty case – a newly created SingletonList should return an empty array.
        SingletonList emptyList = new SingletonList();
        Object[] emptyArray = emptyList.toArray();
        assertEquals("Empty list should produce an array of length 0", 0, emptyArray.length);

        // Test the populated case – after adding a single element the array should contain exactly that element.
        SingletonList populatedList = new SingletonList();
        String expected = "singleElement";
        populatedList.add(expected);   // SingletonList allows a single add when uninitialized
        Object[] populatedArray = populatedList.toArray();

        assertEquals("Populated list should produce an array of length 1", 1, populatedArray.length);
        assertEquals("Array element should be the one added to the list", expected, populatedArray[0]);
    }
}
