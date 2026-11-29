package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_indexOf_19_STest {

    @Test
    public void testIndexOf() {
        // List with a non‑null element
        SingletonList<String> list = new SingletonList<>("hello");
        // The element is present – should return index 0
        assertEquals(0, list.indexOf("hello"));
        // A different element – should return -1
        assertEquals(-1, list.indexOf("world"));
        // Searching for null when the stored element is non‑null – should return -1
        assertEquals(-1, list.indexOf(null));

        // List whose sole element is null
        SingletonList<Object> nullList = new SingletonList<>(null);
        // Null is the stored element – according to the current implementation this returns -1
        // (the SingletonList does not treat a stored null as a match for indexOf(null))
        assertEquals(-1, nullList.indexOf(null));
        // Any non‑null argument – should return -1
        assertEquals(-1, nullList.indexOf("anything"));
    }
}
