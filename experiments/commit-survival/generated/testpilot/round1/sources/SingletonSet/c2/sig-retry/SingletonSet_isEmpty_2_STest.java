package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_isEmpty_2_STest {

    @Test
    public void testIsEmpty() {
        // A SingletonSet that holds a non‑null element must report not empty
        SingletonSet<String> set = new SingletonSet<>("element");
        assertFalse("SingletonSet with an element should not be empty", set.isEmpty());

        // When the stored element is null, the set is considered empty
        SingletonSet<Object> nullSet = new SingletonSet<>(null);
        assertTrue("SingletonSet with a null element should be empty", nullSet.isEmpty());
    }
}
