package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_size_1_SBTest {

    @Test
    public void testSize() {
        // Empty SingletonList – should report size 0
        SingletonList<Object> empty = new SingletonList<>();
        assertEquals("Size of an uninitialized SingletonList should be 0", 0, empty.size());

        // SingletonList with a concrete element – should report size 1
        SingletonList<String> withElement = new SingletonList<>("test");
        assertEquals("Size of a SingletonList containing an element should be 1", 1, withElement.size());
    }
}
