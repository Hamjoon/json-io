package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_contains_3_SBTest {

    @Test
    public void testContains() {
        // List with a concrete element
        SingletonList<String> listWithElement = new SingletonList<>("hello");
        // Positive case: the same object should be reported as contained
        assertTrue("List should contain the element it was created with", listWithElement.contains("hello"));
        // Negative case: a different object should not be reported as contained
        assertFalse("List should not contain a different element", listWithElement.contains("world"));
        // Negative case: null should not be reported as contained (element is non‑null)
        assertFalse("List should not contain null when element is non‑null", listWithElement.contains(null));

        // List created with the no‑arg constructor (element is UNINITIALIZED)
        SingletonList<Object> emptyList = new SingletonList<>();
        // Any argument should return false because the internal element is UNINITIALIZED
        assertFalse("Empty list should not contain any element", emptyList.contains("anything"));
        assertFalse("Empty list should not contain null", emptyList.contains(null));
    }
}
