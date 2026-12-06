package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_toArray_5_STest {

    @Test
    public void testToArray() {
        // Arrange: create a SingletonList containing a single element
        String element = "singleElement";
        SingletonList<String> list = new SingletonList<>(element);

        // Act: invoke toArray()
        Object[] array = list.toArray();

        // Assert: the returned array should contain exactly one element, equal to the original
        assertNotNull("Returned array should not be null", array);
        assertEquals("Array length should be 1 for a singleton list", 1, array.length);
        assertEquals("Array element should match the list element", element, array[0]);
    }
}
