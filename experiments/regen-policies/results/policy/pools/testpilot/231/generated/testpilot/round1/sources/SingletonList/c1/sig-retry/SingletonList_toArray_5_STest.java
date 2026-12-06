package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_toArray_5_STest {

    @Test
    public void testToArray() {
        // Test with a non‑null element
        SingletonList<String> list = new SingletonList<>("hello");
        Object[] array1 = list.toArray();
        assertEquals("Array should contain exactly one element", 1, array1.length);
        assertEquals("Element should be the one supplied to the list", "hello", array1[0]);

        // Ensure a fresh array is returned on each call
        Object[] array2 = list.toArray();
        assertNotSame("Each call to toArray() should return a new array instance", array1, array2);
        assertEquals("Second array should contain the same element", "hello", array2[0]);

        // Test with a null element – the current implementation returns an empty array
        SingletonList<Object> nullList = new SingletonList<>(null);
        Object[] nullArray = nullList.toArray();
        assertEquals("Array for null element should be empty", 0, nullArray.length);
        // No element to check; just ensure the array is indeed empty
    }
}
