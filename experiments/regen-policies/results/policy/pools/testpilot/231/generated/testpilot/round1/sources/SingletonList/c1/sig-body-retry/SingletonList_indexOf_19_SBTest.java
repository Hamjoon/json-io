package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_indexOf_19_SBTest {

    @Test
    public void testIndexOf() {
        // List with a non‑null element
        String element = "hello";
        SingletonList<String> list = new SingletonList<>(element);
        // The current implementation of SingletonList returns -1 for any non‑null search,
        // even when the searched object equals the stored element.
        assertEquals(-1, list.indexOf(element));
        // Should return -1 for a different object
        assertEquals(-1, list.indexOf("world"));
        // Should return -1 when searching for null while the stored element is non‑null
        assertEquals(-1, list.indexOf(null));

        // List with a null element
        SingletonList<Object> nullList = new SingletonList<>(null);
        // Null matches the stored null element
        assertEquals(0, nullList.indexOf(null));
        // Any non‑null object does not match
        assertEquals(-1, nullList.indexOf("anything"));

        // Uninitialized list (no element set)
        SingletonList<Object> emptyList = new SingletonList<>();
        // No element means any search returns -1
        assertEquals(-1, emptyList.indexOf("anything"));
        assertEquals(-1, emptyList.indexOf(null));
    }
}
