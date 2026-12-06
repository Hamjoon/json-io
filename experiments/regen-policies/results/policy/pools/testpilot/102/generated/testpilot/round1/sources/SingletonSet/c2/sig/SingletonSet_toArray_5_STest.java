package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_toArray_5_STest {

    @Test
    public void testToArray() {
        // Arrange: create a SingletonSet containing a known element
        String element = "singleton-element";
        SingletonSet<String> set = new SingletonSet<>(element);

        // Act: retrieve the array representation
        Object[] array = set.toArray();

        // Assert: the array should contain exactly one element, which equals the original element
        assertEquals("Array length should be 1 for a SingletonSet", 1, array.length);
        assertEquals("Array element should be the same as the set's element", element, array[0]);
    }
}
