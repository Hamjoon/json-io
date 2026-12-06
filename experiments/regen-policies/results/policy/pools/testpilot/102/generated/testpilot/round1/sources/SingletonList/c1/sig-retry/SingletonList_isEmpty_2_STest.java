package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_isEmpty_2_STest {

    @Test
    public void testIsEmpty() {
        // A SingletonList that holds a non‑null element must report not empty
        SingletonList<String> nonNullList = new SingletonList<>("element");
        assertFalse("SingletonList containing a non‑null element should not be empty",
                nonNullList.isEmpty());

        // A SingletonList that holds a null element is considered empty by the current implementation
        SingletonList<Object> nullElementList = new SingletonList<>(null);
        assertTrue("SingletonList containing a null element should be reported as empty",
                nullElementList.isEmpty());
    }
}
