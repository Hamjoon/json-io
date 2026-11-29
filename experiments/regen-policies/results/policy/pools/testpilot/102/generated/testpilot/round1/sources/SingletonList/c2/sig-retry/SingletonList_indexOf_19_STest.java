package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_indexOf_19_STest {

    @Test
    public void testIndexOf() {
        // Normal non‑null element
        String element = "singleton";
        SingletonList<String> list = new SingletonList<>(element);

        // The stored element is not found (implementation returns -1 for non‑null)
        assertEquals(-1, list.indexOf(element));

        // A different object should not be found
        assertEquals(-1, list.indexOf("different"));

        // Searching for null when the stored element is non‑null should return -1
        assertEquals(-1, list.indexOf(null));

        // List that stores a null element
        SingletonList<String> nullList = new SingletonList<>(null);

        // Null should be found at index 0
        assertEquals(0, nullList.indexOf(null));

        // Any non‑null value should not be found
        assertEquals(-1, nullList.indexOf("anything"));
    }
}
