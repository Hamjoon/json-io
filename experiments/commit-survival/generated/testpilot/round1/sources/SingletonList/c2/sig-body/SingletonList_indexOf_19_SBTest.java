package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_indexOf_19_SBTest {

    @Test
    public void testIndexOf() {
        // List containing a single element
        SingletonList<String> list = new SingletonList<>("alpha");
        // The element is present at index 0
        assertEquals(0, list.indexOf("alpha"));
        // A different element is not present
        assertEquals(-1, list.indexOf("beta"));
        // Null is not present (element is non‑null)
        assertEquals(-1, list.indexOf(null));

        // List that has not been initialized (empty)
        SingletonList<String> empty = new SingletonList<>();
        // No element should be found
        assertEquals(-1, empty.indexOf("anything"));
        assertEquals(-1, empty.indexOf(null));
    }
}
