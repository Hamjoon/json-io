package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_indexOf_19_SBTest {

    @Test
    public void testIndexOf() {
        // List containing a single element "foo"
        SingletonList<String> list = new SingletonList<>("foo");
        // The element is present – index should be 0
        assertEquals("indexOf should return 0 when the element matches", 0, list.indexOf("foo"));
        // A different element is not present – index should be -1
        assertEquals("indexOf should return -1 when the element does not match", -1, list.indexOf("bar"));
        // List that has not been initialized (contains UNINITIALIZED)
        SingletonList<Object> empty = new SingletonList<>();
        // Any search on an uninitialized list must return -1
        assertEquals("indexOf on an uninitialized list should always return -1", -1, empty.indexOf("anything"));
        assertEquals("indexOf on an uninitialized list should always return -1 for null", -1, empty.indexOf(null));
    }
}
