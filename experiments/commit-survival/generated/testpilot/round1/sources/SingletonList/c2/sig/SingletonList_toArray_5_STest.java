package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_toArray_5_STest {

    @Test
    public void testToArray() {
        // Create a SingletonList containing a single element
        SingletonList<String> list = new SingletonList<>("singleton-element");

        // First call to toArray()
        Object[] firstArray = list.toArray();

        // Verify the array has exactly one element and that element matches the list's content
        assertEquals("Array length should be 1", 1, firstArray.length);
        assertEquals("Array element should match the singleton element", "singleton-element", firstArray[0]);

        // Second call to toArray() should produce a new array instance
        Object[] secondArray = list.toArray();
        assertEquals("Second array length should also be 1", 1, secondArray.length);
        assertEquals("Second array element should match the singleton element", "singleton-element", secondArray[0]);

        // Ensure the two arrays are distinct objects (toArray should not return the same array instance)
        assertNotSame("Each call to toArray() should return a new array instance", firstArray, secondArray);

        // The contents of both arrays should be equal
        assertArrayEquals("Both arrays should contain the same element", firstArray, secondArray);
    }
}
