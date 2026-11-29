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

        // A SingletonSet with a null element should also not be empty (it still holds one element)
        SingletonSet<Object> nullSet = new SingletonSet<>(null);
        assertFalse("SingletonSet containing a null element should not be empty", nullSet.isEmpty());
    }
}
