package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_toArray_5_STest {

    @Test
    public void testToArray() {
        // Arrange: create a SingletonList containing a single element
        String expected = "singleton-element";
        SingletonList<String> list = new SingletonList<>(expected);

        // Act: obtain the array representation
        Object[] firstArray = list.toArray();

        // Assert: the array should contain exactly one element equal to the original
        assertEquals("Array length should be 1", 1, firstArray.length);
        assertEquals("Array element should match the list element", expected, firstArray[0]);

        // Act again to ensure a fresh array is returned each call
        Object[] secondArray = list.toArray();

        // Assert: the two arrays should be different objects but contain equal contents
        assertNotSame("Each call to toArray() should return a new array instance", firstArray, secondArray);
        assertArrayEquals("Both arrays should contain the same element", firstArray, secondArray);
    }
}
