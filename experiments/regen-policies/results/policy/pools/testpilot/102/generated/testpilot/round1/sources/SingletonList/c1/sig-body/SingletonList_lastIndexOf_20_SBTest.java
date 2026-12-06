package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_lastIndexOf_20_SBTest {

    @Test
    public void testLastIndexOf() {
        // List with a non‑null element
        String element = "singleton";
        SingletonList<String> list = new SingletonList<>(element);

        // The element is at index 0, both indexOf and lastIndexOf must return 0
        assertEquals(0, list.lastIndexOf(element));
        assertEquals(list.indexOf(element), list.lastIndexOf(element));

        // Any other object (including null) is not present → -1
        assertEquals(-1, list.lastIndexOf("different"));
        assertEquals(-1, list.lastIndexOf(null));

        // List that contains a null element
        SingletonList<Object> nullList = new SingletonList<>(null);
        assertEquals(0, nullList.lastIndexOf(null));
        assertEquals(-1, nullList.lastIndexOf("anything"));
    }
}
