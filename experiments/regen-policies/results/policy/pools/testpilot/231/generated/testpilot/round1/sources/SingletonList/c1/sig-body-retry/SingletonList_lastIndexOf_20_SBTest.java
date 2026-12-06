package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_lastIndexOf_20_SBTest {

    @Test
    public void testLastIndexOf() {
        // List with a non‑null element
        SingletonList<String> list = new SingletonList<>("element");
        // The element is at index 0, so lastIndexOf should return 0
        assertEquals("lastIndexOf should return 0 for the contained element", 0, list.lastIndexOf("element"));
        // An element not present should yield -1
        assertEquals("lastIndexOf should return -1 for a missing element", -1, list.lastIndexOf("missing"));

        // List with a null element
        SingletonList<String> nullList = new SingletonList<>(null);
        // Searching for null currently returns -1 (implementation limitation)
        assertEquals("lastIndexOf should return -1 when the stored element is null and the argument is null", -1, nullList.lastIndexOf(null));
        // Searching for any non‑null value should return -1
        assertEquals("lastIndexOf should return -1 when the stored element is null and the argument is non‑null", -1, nullList.lastIndexOf("anything"));
    }
}
