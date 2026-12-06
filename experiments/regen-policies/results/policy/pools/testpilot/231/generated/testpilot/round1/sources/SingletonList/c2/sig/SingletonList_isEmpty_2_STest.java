package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_isEmpty_2_STest {

    @Test
    public void testIsEmpty() {
        // A SingletonList containing a non‑null element should report not empty
        SingletonList<String> nonEmpty = new SingletonList<>("hello");
        assertFalse("SingletonList with a value should not be empty", nonEmpty.isEmpty());

        // A SingletonList constructed with a null element should report empty
        SingletonList<String> empty = new SingletonList<>(null);
        assertTrue("SingletonList with a null value should be empty", empty.isEmpty());
    }
}
