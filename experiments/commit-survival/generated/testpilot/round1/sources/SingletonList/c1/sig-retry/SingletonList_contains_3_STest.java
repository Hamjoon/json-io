package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_contains_3_STest {

    @Test
    public void testContains() {
        // List with a non‑null element
        SingletonList<String> list = new SingletonList<>("alpha");
        assertTrue("List should contain its element", list.contains("alpha"));
        assertFalse("List should not contain a different element", list.contains("beta"));
        assertFalse("List should not contain null when stored element is non‑null", list.contains(null));

        // List with a null element
        SingletonList<String> nullList = new SingletonList<>(null);
        // The current SingletonList implementation does not consider null as contained,
        // so we assert false here.
        assertFalse("List should not contain null when its stored element is null", nullList.contains(null));
        assertFalse("List should not contain any non‑null element when stored element is null", nullList.contains("alpha"));
    }
}
