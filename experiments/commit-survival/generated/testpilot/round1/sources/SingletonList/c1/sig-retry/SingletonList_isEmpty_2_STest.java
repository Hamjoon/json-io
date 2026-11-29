package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_isEmpty_2_STest {

    @Test
    public void testIsEmpty() {
        // A SingletonList created with a non‑null element should report not empty.
        SingletonList<String> list = new SingletonList<>("element");
        assertFalse("SingletonList with an element should not be empty", list.isEmpty());

        // A SingletonList created with a null element is considered empty by the implementation.
        SingletonList<Object> nullList = new SingletonList<>(null);
        assertTrue("SingletonList with a null element should be empty", nullList.isEmpty());
    }
}
