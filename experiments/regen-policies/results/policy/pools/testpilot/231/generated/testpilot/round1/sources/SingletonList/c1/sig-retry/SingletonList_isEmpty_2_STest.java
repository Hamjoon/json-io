package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_isEmpty_2_STest {

    @Test
    public void testIsEmpty() {
        // A SingletonList with a non‑null element should never be empty
        SingletonList<String> list = new SingletonList<>("element");
        assertFalse("SingletonList with a value must report not empty", list.isEmpty());

        // A SingletonList can hold a null element; the implementation treats this as empty
        SingletonList<String> nullList = new SingletonList<>(null);
        assertTrue("SingletonList holding null must report empty", nullList.isEmpty());
    }
}
