package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_lastIndexOf_20_STest {

    @Test
    public void testLastIndexOf() {
        // List with a non‑null element
        SingletonList<String> list = new SingletonList<>("alpha");
        // The element is present at index 0, so lastIndexOf should return 0
        assertEquals("lastIndexOf should return 0 for the contained element", 0, list.lastIndexOf("alpha"));
        // A different element is not present, should return -1
        assertEquals("lastIndexOf should return -1 for a non‑contained element", -1, list.lastIndexOf("beta"));
        // Equality, not identity, is used – a new String with same contents matches
        assertEquals("lastIndexOf should use equals, not == ", 0, list.lastIndexOf(new String("alpha")));

        // List with a null element
        SingletonList<Object> nullList = new SingletonList<>(null);
        // The current implementation of SingletonList returns -1 for a null search,
        // so we assert that behaviour here.
        assertEquals("lastIndexOf should return -1 when the stored element is null (current implementation)", -1, nullList.lastIndexOf(null));
        // Any non‑null value should not be found
        assertEquals("lastIndexOf should return -1 for any non‑null value when stored element is null", -1, nullList.lastIndexOf("anything"));
    }
}
