package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link SingletonList#removeAll(java.util.Collection)}.
 */
public class SingletonList_removeAll_12_STest {

    @Test
    public void testRemoveAll() {
        // ---- case 1: collection contains the sole element ----
        SingletonList<String> list1 = new SingletonList<>("alpha");
        // removeAll should return true and the list becomes empty
        boolean changed1 = list1.removeAll(Collections.singleton("alpha"));
        assertTrue("removeAll should report a change when the element is removed", changed1);
        assertEquals("List should be empty after removal", 0, list1.size());
        assertTrue("isEmpty() must be true after removal", list1.isEmpty());

        // ---- case 2: collection does NOT contain the sole element ----
        SingletonList<String> list2 = new SingletonList<>("beta");
        // removeAll should return false and the list must stay unchanged
        boolean changed2 = list2.removeAll(Collections.singleton("gamma"));
        assertFalse("removeAll should report no change when the element is not present", changed2);
        assertEquals("List size must remain 1 when nothing is removed", 1, list2.size());
        assertEquals("The original element must still be present", "beta", list2.get(0));
    }
}
