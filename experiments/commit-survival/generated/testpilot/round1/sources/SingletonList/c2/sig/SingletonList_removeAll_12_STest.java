package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collection;
import java.util.Collections;

/**
 * Tests for {@link SingletonList#removeAll(Collection)}.
 */
public class SingletonList_removeAll_12_STest {

    @Test
    public void testRemoveAll() {
        // Create a singleton list containing a single element.
        SingletonList<String> list = new SingletonList<>("foo");

        // 1. removeAll with a collection that contains the element -> should remove it.
        Collection<String> containsFoo = Collections.singleton("foo");
        boolean changed = list.removeAll(containsFoo);
        assertTrue("removeAll should return true when the element is removed", changed);
        assertTrue("List should be empty after removal", list.isEmpty());
        assertEquals("Size should be 0 after removal", 0, list.size());

        // 2. removeAll again with the same collection -> nothing to remove, should return false.
        changed = list.removeAll(containsFoo);
        assertFalse("removeAll should return false when nothing is removed", changed);
        assertTrue("List should remain empty", list.isEmpty());

        // 3. removeAll with a collection that does NOT contain the element -> no change.
        SingletonList<String> list2 = new SingletonList<>("bar");
        Collection<String> doesNotContainBar = Collections.singleton("baz");
        changed = list2.removeAll(doesNotContainBar);
        assertFalse("removeAll should return false when collection does not contain the element", changed);
        assertFalse("List should still contain its element", list2.isEmpty());
        assertEquals("Size should remain 1", 1, list2.size());

        // 4. removeAll with null should throw NullPointerException.
        try {
            list2.removeAll(null);
            fail("removeAll(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
