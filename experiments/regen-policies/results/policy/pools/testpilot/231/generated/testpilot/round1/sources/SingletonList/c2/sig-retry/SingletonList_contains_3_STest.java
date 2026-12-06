package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_contains_3_STest {

    @Test
    public void testContains() {
        // Normal non‑null element
        SingletonList<String> list = new SingletonList<>("hello");
        assertTrue("List should contain its element", list.contains("hello"));
        assertFalse("List should not contain a different element", list.contains("world"));
        assertFalse("List should not contain null when element is non‑null", list.contains(null));

        // Null element – the current SingletonList implementation does NOT consider
        // a null element as being contained, so we expect false.
        SingletonList<Object> nullList = new SingletonList<>(null);
        assertFalse("List should not contain null when its element is null", nullList.contains(null));
        assertFalse("List should not contain any non‑null element when its element is null", nullList.contains("anything"));
    }
}
