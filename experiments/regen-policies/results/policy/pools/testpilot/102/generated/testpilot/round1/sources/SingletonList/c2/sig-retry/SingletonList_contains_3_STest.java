package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_contains_3_STest {

    @Test
    public void testContains() {
        // Normal non‑null element
        SingletonList<String> list = new SingletonList<>("foo");
        assertTrue("List should contain its single element", list.contains("foo"));
        assertFalse("List should not contain a different element", list.contains("bar"));

        // Null element handling – SingletonList does not consider a null element as contained
        SingletonList<Object> nullList = new SingletonList<>(null);
        assertFalse("List should not contain null when its element is null", nullList.contains(null));
        assertFalse("List should not contain a non‑null element when its element is null", nullList.contains("anything"));
    }
}
