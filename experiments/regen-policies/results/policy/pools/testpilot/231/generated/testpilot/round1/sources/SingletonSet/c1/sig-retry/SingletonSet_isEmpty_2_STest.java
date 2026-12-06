// Use this package and copy the imports your test needs.
package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_isEmpty_2_STest {

    @Test
    public void testIsEmpty() {
        // A SingletonSet always contains exactly one element, even if that element is null.
        // When the element is non‑null, the set must not be empty.
        SingletonSet<String> set = new SingletonSet<>("value");
        assertFalse("SingletonSet with a non‑null element should not be empty", set.isEmpty());

        // When the element is null, the set is considered empty by the current implementation.
        SingletonSet<Object> nullSet = new SingletonSet<>(null);
        assertTrue("SingletonSet with a null element should be empty", nullSet.isEmpty());
    }
}
