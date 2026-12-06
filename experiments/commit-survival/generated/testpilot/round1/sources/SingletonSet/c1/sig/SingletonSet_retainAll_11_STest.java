package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collection;
import java.util.Collections;
import java.util.ArrayList;

public class SingletonSet_retainAll_11_STest {

    @Test
    public void testRetainAll() {
        // Case 1: the collection contains the singleton element – no change expected
        SingletonSet<String> set = new SingletonSet<>("alpha");
        Collection<String> containing = Collections.singleton("alpha");
        boolean changed = set.retainAll(containing);
        assertFalse("retainAll should return false when the element is retained", changed);
        assertTrue("Set should still contain the element after retainAll", set.contains("alpha"));
        assertEquals("Set size should remain 1", 1, set.size());

        // Case 2: the collection does NOT contain the singleton element – set should become empty
        SingletonSet<Integer> intSet = new SingletonSet<>(42);
        Collection<Integer> empty = Collections.emptyList();
        boolean changed2 = intSet.retainAll(empty);
        assertTrue("retainAll should return true when the element is removed", changed2);
        assertTrue("Set should be empty after retainAll with non‑matching collection", intSet.isEmpty());
        assertEquals("Set size should be 0 after removal", 0, intSet.size());
    }
}
