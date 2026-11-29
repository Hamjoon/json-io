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
        // List with a single element "test"
        SingletonList<String> list = new SingletonList<>("test");

        // Collection that contains the element – removal should succeed
        List<String> containing = Collections.singletonList("test");
        boolean changed = list.removeAll(containing);
        assertTrue("removeAll should return true when the element is removed", changed);
        assertEquals("List should be empty after removal", 0, list.size());

        // Removing again with the same collection – nothing to remove
        boolean changedAgain = list.removeAll(containing);
        assertFalse("removeAll should return false when there is nothing to remove", changedAgain);
        assertEquals("List should remain empty", 0, list.size());

        // New list for a negative test
        SingletonList<String> anotherList = new SingletonList<>("abc");
        List<String> notContaining = Collections.singletonList("def");
        boolean notChanged = anotherList.removeAll(notContaining);
        assertFalse("removeAll should return false when the collection does not contain the element", notChanged);
        assertEquals("List should still contain its single element", 1, anotherList.size());
        assertEquals("The remaining element should be unchanged", "abc", anotherList.get(0));
    }
}
