package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_size_1_SBTest {

    @Test
    public void testSize() {
        // An empty SingletonList should report size 0
        SingletonList<Object> empty = new SingletonList<>();
        assertEquals("Size should be 0 when the list is uninitialized", 0, empty.size());

        // A SingletonList created with an element should report size 1
        SingletonList<String> singleton = new SingletonList<>("element");
        assertEquals("Size should be 1 when the list contains an element", 1, singleton.size());
    }
}
