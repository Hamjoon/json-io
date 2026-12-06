package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_isEmpty_2_SBTest {

    @Test
    public void testIsEmpty() {
        // Empty instance – should report true
        SingletonList empty = new SingletonList();
        assertTrue("Empty SingletonList should be empty", empty.isEmpty());

        // Non‑empty instance – should report false
        SingletonList nonEmpty = new SingletonList("test");
        assertFalse("SingletonList with an element should not be empty", nonEmpty.isEmpty());
    }
}
