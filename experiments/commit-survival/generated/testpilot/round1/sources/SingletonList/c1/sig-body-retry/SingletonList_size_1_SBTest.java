package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_size_1_SBTest {

    @Test
    public void testSize() {
        // Default constructor should produce a list that is uninitialized → size 0
        SingletonList<Object> emptyList = new SingletonList<>();
        assertEquals("Size should be 0 for an uninitialized SingletonList", 0, emptyList.size());

        // Constructor with a non‑null element → size 1
        SingletonList<String> singleton = new SingletonList<>("element");
        assertEquals("Size should be 1 when the list holds a non‑null element", 1, singleton.size());

        // Constructor with a null element is considered empty → size 0
        SingletonList<Object> nullElementList = new SingletonList<>(null);
        assertEquals("Size should be 0 when the list holds a null element", 0, nullElementList.size());
    }
}
