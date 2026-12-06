package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_set_16_STest {

    @Test
    public void testSet() {
        // Create a SingletonList with an initial element
        SingletonList<String> list = new SingletonList<>("original");

        // Replace the element at index 0 and verify the returned old value
        String oldValue = list.set(0, "new");
        assertEquals("original", oldValue);
        // Verify that the list now contains the new element
        assertEquals("new", list.get(0));

        // Verify that attempting to set an element at an invalid index throws
        try {
            list.set(1, "shouldFail");
            fail("Expected IndexOutOfBoundsException for index 1");
        } catch (IndexOutOfBoundsException expected) {
            // expected exception
        }
    }
}
