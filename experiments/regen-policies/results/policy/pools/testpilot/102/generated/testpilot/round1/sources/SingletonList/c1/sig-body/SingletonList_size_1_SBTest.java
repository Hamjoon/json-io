package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_size_1_SBTest {

    @Test
    public void testSize() {
        // Verify size is 0 when the list is uninitialized
        SingletonList<Object> empty = new SingletonList<>();
        assertEquals("Size should be 0 when uninitialized", 0, empty.size());

        // Verify size becomes 1 after adding a single element
        SingletonList<Object> list = new SingletonList<>();
        list.add("element");
        assertEquals("Size should be 1 after adding an element", 1, list.size());
    }
}
