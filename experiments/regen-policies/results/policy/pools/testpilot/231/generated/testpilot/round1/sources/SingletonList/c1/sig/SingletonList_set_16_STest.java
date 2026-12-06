package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_set_16_STest {

    @Test
    public void testSet() {
        // Create a SingletonList with an initial element
        SingletonList<String> list = new SingletonList<>("first");

        // Valid set operation at index 0
        String previous = list.set(0, "second");
        assertEquals("The set method should return the previous element", "first", previous);
        assertEquals("The element at index 0 should be replaced", "second", list.get(0));
        assertEquals("Size must remain 1 after set", 1, list.size());

        // Invalid set operation: index out of bounds (positive)
        try {
            list.set(1, "third");
            fail("Expected IndexOutOfBoundsException for index 1");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }

        // Invalid set operation: index out of bounds (negative)
        try {
            list.set(-1, "fourth");
            fail("Expected IndexOutOfBoundsException for index -1");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }
    }
}
