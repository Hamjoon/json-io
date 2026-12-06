package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_isEmpty_2_STest {

    @Test
    public void testIsEmpty() {
        // A SingletonSet with a non‑null element should not be empty
        SingletonSet<String> nonNullSet = new SingletonSet<>("element");
        assertFalse("SingletonSet containing a non‑null element should not be empty", nonNullSet.isEmpty());

        // A SingletonSet with a null element is considered empty
        SingletonSet<Object> nullSet = new SingletonSet<>(null);
        assertTrue("SingletonSet containing a null element should be empty", nullSet.isEmpty());
    }
}
