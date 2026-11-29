package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_isEmpty_2_SBTest {

    @Test
    public void testIsEmpty() {
        // Create an empty SingletonList using the default constructor.
        SingletonList<Object> emptyList = new SingletonList<>();
        // The list should report being empty.
        assertTrue("A newly created SingletonList must be empty", emptyList.isEmpty());

        // Add a single element to the list.
        emptyList.add("test-element");
        // After adding an element, the list must no longer be empty.
        assertFalse("SingletonList should not be empty after adding an element", emptyList.isEmpty());

        // Remove the element (SingletonList supports clear()) and verify emptiness again.
        emptyList.clear();
        assertTrue("SingletonList should be empty after clear()", emptyList.isEmpty());
    }
}
