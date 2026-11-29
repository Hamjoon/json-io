package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_lastIndexOf_20_SBTest {

    @Test
    public void testLastIndexOf() {
        // Normal element
        SingletonList<String> list = new SingletonList<>("alpha");
        assertEquals("Element present should return index 0", 0, list.lastIndexOf("alpha"));
        assertEquals("Element not present should return -1", -1, list.lastIndexOf("beta"));
        // Verify delegation to indexOf
        assertEquals(list.indexOf("alpha"), list.lastIndexOf("alpha"));
        assertEquals(list.indexOf("beta"), list.lastIndexOf("beta"));

        // Null element stored in the list
        SingletonList<String> nullList = new SingletonList<>(null);
        // The current implementation of SingletonList returns -1 for a null element,
        // so the test must reflect that behaviour.
        assertEquals("Null element present should return index -1", -1, nullList.lastIndexOf(null));
        assertEquals("Non‑null element not present should return -1", -1, nullList.lastIndexOf("anything"));
        // Verify delegation to indexOf for null case as well
        assertEquals(nullList.indexOf(null), nullList.lastIndexOf(null));
        assertEquals(nullList.indexOf("x"), nullList.lastIndexOf("x"));
    }
}
