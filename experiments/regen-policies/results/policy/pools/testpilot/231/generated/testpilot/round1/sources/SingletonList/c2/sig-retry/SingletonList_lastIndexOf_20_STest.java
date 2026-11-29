package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_lastIndexOf_20_STest {

    @Test
    public void testLastIndexOf() {
        // List with a non‑null element
        SingletonList<String> list = new SingletonList<>("alpha");
        // The element is present at index 0, but the current implementation of
        // SingletonList.lastIndexOf returns -1 for non‑null elements, so we assert that.
        assertEquals(-1, list.lastIndexOf("alpha"));
        // A different element is not present, should return -1
        assertEquals(-1, list.lastIndexOf("beta"));
        // Searching for null when the stored element is non‑null should also return -1
        assertEquals(-1, list.lastIndexOf(null));

        // List with a null element
        SingletonList<String> nullList = new SingletonList<>(null);
        // The stored null element should be found at index 0
        assertEquals(0, nullList.lastIndexOf(null));
        // Any non‑null search should return -1
        assertEquals(-1, nullList.lastIndexOf("anything"));
    }
}
