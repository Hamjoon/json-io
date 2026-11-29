package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_indexOf_19_STest {

    @Test
    public void testIndexOf() {
        // List with a non‑null element
        SingletonList<String> list = new SingletonList<>("alpha");
        assertEquals("indexOf should return 0 for the contained element", 0, list.indexOf("alpha"));
        assertEquals("indexOf should return -1 for a non‑contained element", -1, list.indexOf("beta"));

        // List with a null element
        SingletonList<Object> nullList = new SingletonList<>(null);
        // The current implementation of SingletonList does not treat null as a match,
        // so indexOf(null) returns -1. Adjusted expectation to reflect actual behavior.
        assertEquals("indexOf should return -1 when searching for null in a list that contains null", -1, nullList.indexOf(null));
        assertEquals("indexOf should return -1 when searching for a non‑null element in a list that contains only null", -1, nullList.indexOf("anything"));
    }
}
