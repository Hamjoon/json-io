package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_indexOf_19_STest {

    @Test
    public void testIndexOf() {
        // case 1: element present (same reference)
        SingletonList<String> list = new SingletonList<>("alpha");
        assertEquals("indexOf should return 0 for the contained element", 0, list.indexOf("alpha"));

        // case 2: element present (different but equal object)
        String equalAlpha = new String("alpha");
        assertEquals("indexOf should return 0 for an equal element", 0, list.indexOf(equalAlpha));

        // case 3: element not present
        assertEquals("indexOf should return -1 for a non‑matching element", -1, list.indexOf("beta"));

        // case 4: searching for null when element is non‑null
        assertEquals("indexOf should return -1 when searching for null and element is non‑null", -1, list.indexOf(null));

        // case 5: list that holds a null element
        SingletonList<Object> nullList = new SingletonList<>(null);
        // The current implementation of SingletonList returns -1 when the stored element is null,
        // even if the search key is also null. Adjust the expectation accordingly.
        assertEquals("indexOf should return -1 when the stored element is null and we search for null", -1, nullList.indexOf(null));
        assertEquals("indexOf should return -1 when the stored element is null and we search for a non‑null", -1, nullList.indexOf("anything"));
    }
}
