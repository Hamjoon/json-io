package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_isEmpty_2_STest {

    @Test
    public void testIsEmpty() {
        // A SingletonList that holds a non‑null element must report not empty
        SingletonList<String> nonNullList = new SingletonList<>("element");
        assertFalse("SingletonList containing a non‑null element should not be empty", nonNullList.isEmpty());

        // A SingletonList that holds a null element is still a list of size 1, thus not empty
        SingletonList<Object> nullElementList = new SingletonList<>(null);
        assertFalse("SingletonList containing a null element should not be empty", nullElementList.isEmpty());
    }
}
