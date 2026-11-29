package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collection;
import java.util.Collections;

public class SingletonList_retainAll_13_STest {

    @Test
    public void testRetainAll() {
        // Case 1: collection contains the sole element – retainAll should report no change
        SingletonList<String> list1 = new SingletonList<>("alpha");
        Collection<String> containsAlpha = Collections.singleton("alpha");
        boolean changed1 = list1.retainAll(containsAlpha);
        assertFalse("retainAll should return false when the element is retained", changed1);
        assertEquals("List size should remain 1 after retainAll with containing collection", 1, list1.size());
        assertEquals("The retained element should still be present", "alpha", list1.get(0));

        // Case 2: collection does NOT contain the sole element – retainAll should clear the list
        SingletonList<String> list2 = new SingletonList<>("beta");
        Collection<String> empty = Collections.emptySet();
        boolean changed2 = list2.retainAll(empty);
        assertTrue("retainAll should return true when the element is removed", changed2);
        assertEquals("List should be empty after retainAll with non‑containing collection", 0, list2.size());
        assertTrue("isEmpty() should report true after element removal", list2.isEmpty());
    }
}
