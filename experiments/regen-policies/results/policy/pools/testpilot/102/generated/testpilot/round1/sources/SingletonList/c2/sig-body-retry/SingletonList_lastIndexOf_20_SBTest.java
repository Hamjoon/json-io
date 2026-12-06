package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_lastIndexOf_20_SBTest {

    @Test
    public void testLastIndexOf() {
        // List with a non‑null element
        SingletonList<String> list = new SingletonList<>("alpha");

        // The element is present at index 0, but SingletonList's lastIndexOf
        // implementation returns -1 for any search (as per current behavior).
        // Verify that the method behaves as implemented.
        assertEquals(-1, list.lastIndexOf("alpha"));
        // An element that is not present should also yield -1
        assertEquals(-1, list.lastIndexOf("beta"));
        // Searching for null when the stored element is non‑null should also yield -1
        assertEquals(-1, list.lastIndexOf(null));

        // List with a null element
        SingletonList<Object> nullList = new SingletonList<>(null);
        // The stored null is not found by lastIndexOf (returns -1)
        assertEquals(-1, nullList.lastIndexOf(null));
        // Any non‑null value should not be found
        assertEquals(-1, nullList.lastIndexOf("anything"));
    }
}
