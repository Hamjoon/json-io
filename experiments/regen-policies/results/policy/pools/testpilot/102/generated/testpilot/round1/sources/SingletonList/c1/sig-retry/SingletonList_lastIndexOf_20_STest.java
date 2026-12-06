package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_lastIndexOf_20_STest {

    @Test
    public void testLastIndexOf() {
        // List with a non‑null element
        SingletonList<String> list = new SingletonList<>("foo");

        // The element is present – lastIndexOf should return index 0
        assertEquals("lastIndexOf should return 0 for the contained element", 0, list.lastIndexOf("foo"));

        // A different element is not present – should return -1
        assertEquals("lastIndexOf should return -1 for a non‑contained element", -1, list.lastIndexOf("bar"));

        // Searching for null when the list does not contain null – should return -1
        assertEquals("lastIndexOf should return -1 when searching for null in a non‑null list", -1, list.lastIndexOf(null));

        // List with a null element
        SingletonList<Object> nullList = new SingletonList<>(null);

        // The null element is NOT considered present by the current implementation – lastIndexOf should return -1
        assertEquals("lastIndexOf should return -1 for a contained null element (current behavior)", -1, nullList.lastIndexOf(null));

        // Any non‑null element is not present – should return -1
        assertEquals("lastIndexOf should return -1 for any non‑null element when list holds null", -1, nullList.lastIndexOf("anything"));
    }
}
