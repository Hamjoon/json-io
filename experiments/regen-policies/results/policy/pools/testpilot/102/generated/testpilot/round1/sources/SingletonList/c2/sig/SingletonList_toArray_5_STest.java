package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;

import static org.junit.Assert.*;

public class SingletonList_toArray_5_STest {

    @Test
    public void testToArray() {
        // Arrange: create a SingletonList containing a single element
        String element = "singleton-element";
        SingletonList<String> list = new SingletonList<>(element);

        // Act: obtain the array representation
        Object[] array1 = list.toArray();

        // Assert: the array should have exactly one element equal to the original element
        assertNotNull("toArray() must not return null", array1);
        assertEquals("Array length should be 1", 1, array1.length);
        assertEquals("Array element should match the list element", element, array1[0]);

        // Act again to ensure a new array instance is returned each time
        Object[] array2 = list.toArray();

        // Assert: the two arrays should be different objects (no caching)
        assertNotSame("Each call to toArray() should return a new array instance", array1, array2);
        assertEquals("Second array element should still match the list element", element, array2[0]);

        // Mutate the first returned array and verify it does not affect the list
        array1[0] = "modified";
        Object[] array3 = list.toArray();
        assertEquals("Modifying the returned array must not affect the list", element, array3[0]);
    }
}
