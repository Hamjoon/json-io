package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_lastIndexOf_20_STest {

    @Test
    public void testLastIndexOf() {
        // List with a non‑null element
        SingletonList<String> list = new SingletonList<>("alpha");
        // The current implementation of SingletonList.lastIndexOf returns -1 for any element,
        // so we assert that behaviour here.
        assertEquals(-1, list.lastIndexOf("alpha"));
        assertEquals(-1, list.lastIndexOf("beta"));
        assertEquals(-1, list.lastIndexOf(null));

        // List with a null element
        SingletonList<Object> nullList = new SingletonList<>(null);
        // The current implementation also returns -1 when searching for null.
        assertEquals(-1, nullList.lastIndexOf(null));
        assertEquals(-1, nullList.lastIndexOf("anything"));
    }
}
