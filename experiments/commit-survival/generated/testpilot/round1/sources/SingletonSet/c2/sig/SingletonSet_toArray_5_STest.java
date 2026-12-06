package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_toArray_5_STest {

    @Test
    public void testToArray() {
        // Arrange: create a SingletonSet containing a known element
        String element = "singleton-element";
        SingletonSet<String> set = new SingletonSet<>(element);

        // Act: obtain the array representation
        Object[] array1 = set.toArray();

        // Assert: the array should contain exactly one element, which equals the original element
        assertNotNull("toArray() must not return null", array1);
        assertEquals("Array length should be 1 for a singleton set", 1, array1.length);
        assertEquals("Array element should be the singleton element", element, array1[0]);

        // Act again to ensure a fresh array is returned each call
        Object[] array2 = set.toArray();

        // Assert: the second array should be a different instance (no shared mutable state)
        assertNotSame("Each call to toArray() should return a new array instance", array1, array2);
        assertEquals("Second array element should still match the singleton element", element, array2[0]);
    }
}
