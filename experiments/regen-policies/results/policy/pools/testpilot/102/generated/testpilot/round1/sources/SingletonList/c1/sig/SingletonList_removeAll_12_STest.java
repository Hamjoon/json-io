package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collection;
import java.util.Collections;

public class SingletonList_removeAll_12_STest {

    @Test
    public void testRemoveAll() {
        // Case 1: the collection contains the sole element – list should become empty and return true
        SingletonList<String> list = new SingletonList<>("a");
        Collection<String> containsA = Collections.singleton("a");
        boolean changed = list.removeAll(containsA);
        assertTrue("removeAll should report a change when the element is present", changed);
        assertEquals("List should be empty after removal", 0, list.size());

        // Case 2: the collection does NOT contain the sole element – list stays unchanged and returns false
        list = new SingletonList<>("b");
        Collection<String> containsAOnly = Collections.singleton("a");
        boolean notChanged = list.removeAll(containsAOnly);
        assertFalse("removeAll should report no change when the element is absent", notChanged);
        assertEquals("List should still contain one element", 1, list.size());
        assertEquals("The remaining element should be unchanged", "b", list.get(0));
    }
}
