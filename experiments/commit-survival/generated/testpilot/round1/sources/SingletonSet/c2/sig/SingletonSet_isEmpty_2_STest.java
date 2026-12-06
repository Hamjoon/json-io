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

        // Even when the stored element is null, the set still contains one entry
        SingletonSet<Object> nullSet = new SingletonSet<>(null);
        assertFalse("SingletonSet with a null element should not be empty", nullSet.isEmpty());
    }
}
