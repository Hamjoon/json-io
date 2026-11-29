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

        // Act: obtain the array representation
        Object[] array = set.toArray();

        // Assert: the array is non‑null, has exactly one entry and that entry is the original element
        assertNotNull("toArray() should not return null", array);
        assertEquals("Array length should be 1 for a singleton set", 1, array.length);
        assertSame("Array element should be the same instance stored in the set", element, array[0]);

        // Additional sanity check: the returned array must be a fresh copy, not the internal storage
        array[0] = "different";
        Object[] secondArray = set.toArray();
        assertSame("Subsequent toArray() call must still return the original element",
                element, secondArray[0]);
    }
}
