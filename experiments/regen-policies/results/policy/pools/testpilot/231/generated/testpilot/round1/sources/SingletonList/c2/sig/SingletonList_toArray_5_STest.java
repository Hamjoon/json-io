package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SingletonList_toArray_5_STest {

    @Test
    public void testToArray() {
        // Arrange: create a SingletonList containing a known element
        String element = "testElement";
        SingletonList<String> list = new SingletonList<>(element);

        // Act: obtain the array representation
        Object[] array = list.toArray();

        // Assert: the array should contain exactly one element equal to the original
        assertEquals("Array length should be 1", 1, array.length);
        assertEquals("Array element should match the list element", element, array[0]);

        // Additional checks: each call returns a fresh array instance
        Object[] secondArray = list.toArray();
        assertNotSame("Each toArray() call should return a new array instance", array, secondArray);

        // Modifying the returned array must not affect the list's stored element
        secondArray[0] = "modified";
        Object[] thirdArray = list.toArray();
        assertEquals("Original element should remain unchanged after external array modification",
                     element, thirdArray[0]);
    }
}
