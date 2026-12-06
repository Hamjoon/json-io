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

        // A SingletonList can also hold a null element, but it still represents one item
        SingletonList<String> nullList = new SingletonList<>(null);
        assertFalse("SingletonList holding null must also report not empty", nullList.isEmpty());
    }
}
