package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_toArray_5_STest {

    @Test
    public void testToArray() {
        // Arrange: create a SingletonSet containing a single element
        String element = "singleton-element";
        SingletonSet set = new SingletonSet(element);

        // Act: obtain the array representation
        Object[] array = set.toArray();

        // Assert: the array should contain exactly one element equal to the original
        assertNotNull("toArray() returned null", array);
        assertEquals("Array length should be 1", 1, array.length);
        assertEquals("Array element should match the set element", element, array[0]);

        // Additional check: each call should return a new array instance
        Object[] secondArray = set.toArray();
        assertNotSame("Each call to toArray() should return a new array instance", array, secondArray);
        assertArrayEquals("Both arrays should contain the same element", array, secondArray);
    }
}
