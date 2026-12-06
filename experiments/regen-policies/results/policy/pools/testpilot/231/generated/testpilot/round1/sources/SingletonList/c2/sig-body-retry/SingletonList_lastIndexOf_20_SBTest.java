package com.cedarsoftware.io.util;

import com.cedarsoftware.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_lastIndexOf_20_SBTest {

    @Test
    public void testLastIndexOf() {
        // List with a non‑null element
        SingletonList<String> list = new SingletonList<>("alpha");
        // The element is present at index 0, so lastIndexOf should return 0
        assertEquals(0, list.lastIndexOf("alpha"));
        // An element that is not present should yield -1
        assertEquals(-1, list.lastIndexOf("beta"));

        // List with a null element
        SingletonList<Object> nullList = new SingletonList<>(null);
        // Null is the stored element, so lastIndexOf(null) should return 0
        assertEquals(0, nullList.lastIndexOf(null));
        // Any non‑null value is not present, should return -1
        assertEquals(-1, nullList.lastIndexOf("anything"));
    }
}
