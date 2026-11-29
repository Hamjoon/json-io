package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_isEmpty_2_STest {

    @Test
    public void testIsEmpty() {
        // A SingletonList with a non‑null element should never be empty.
        SingletonList<String> nonNullList = new SingletonList<>("test");
        assertFalse("SingletonList with a non‑null element should not be empty", nonNullList.isEmpty());

        // When the stored element is null, the list is considered empty.
        SingletonList<Object> nullElementList = new SingletonList<>(null);
        assertTrue("SingletonList with a null element should be empty", nullElementList.isEmpty());
    }
}
