package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_contains_3_SBTest {

    @Test
    public void testContains() {
        // Create a SingletonList that holds a single element "hello"
        SingletonList<String> list = new SingletonList<>("hello");

        // The list should report that it contains the element it was created with
        assertTrue("List should contain its own element", list.contains("hello"));

        // It should not contain a different string
        assertFalse("List should not contain a different string", list.contains("world"));

        // It should not contain null when the stored element is non‑null
        assertFalse("List should not contain null when element is non‑null", list.contains(null));

        // It should not contain an object of an unrelated type
        assertFalse("List should not contain an object of a different type", list.contains(123));
    }
}
