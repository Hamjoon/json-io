package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_lastIndexOf_20_STest {

    @Test
    public void testLastIndexOf() {
        // List with a non‑null element
        SingletonList<String> list = new SingletonList<>("foo");
        // The element is present at index 0, so lastIndexOf should return 0
        assertEquals(0, list.lastIndexOf("foo"));
        // A different element is not present, should return -1
        assertEquals(-1, list.lastIndexOf("bar"));
        // Searching for null when the stored element is non‑null should return -1
        assertEquals(-1, list.lastIndexOf(null));

        // List with a null element
        SingletonList<String> nullList = new SingletonList<>(null);
        // The stored null should be found at index 0
        assertEquals(0, nullList.lastIndexOf(null));
        // Any non‑null value should not be found
        assertEquals(-1, nullList.lastIndexOf("anything"));
    }
}
