package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_size_1_STest {

    @Test
    public void testSize() {
        // Create a SingletonList containing a single element
        SingletonList<String> list = new SingletonList<>("element");
        // Verify that size() reports exactly one element
        assertEquals("Size should be 1 for a singleton list", 1, list.size());
    }
}
