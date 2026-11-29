package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link SingletonList#retainAll(java.util.Collection)}.
 */
public class SingletonList_retainAll_13_STest {

    @Test
    public void testRetainAll() {
        // Create a SingletonList containing a single element.
        String element = "foo";
        SingletonList<String> list = new SingletonList<>(element);

        // -----------------------------------------------------------------
        // Case 1: the supplied collection contains the element.
        // retainAll should NOT modify the list and must return false.
        // -----------------------------------------------------------------
        List<String> containing = Collections.singletonList("foo");
        boolean changedWhenContained = list.retainAll(containing);

        assertFalse("retainAll should return false when the element is retained", changedWhenContained);
        assertEquals("List size should remain 1 when element is retained", 1, list.size());
        assertEquals("The retained element should still be present", "foo", list.get(0));

        // -----------------------------------------------------------------
        // Case 2: the supplied collection does NOT contain the element.
        // retainAll should remove the element, making the list empty, and must return true.
        // -----------------------------------------------------------------
        List<String> notContaining = Collections.singletonList("bar");
        boolean changedWhenNotContained = list.retainAll(notContaining);

        assertTrue("retainAll should return true when the element is removed", changedWhenNotContained);
        assertTrue("List should be empty after the element is removed", list.isEmpty());
        assertEquals("List size should be 0 after removal", 0, list.size());
    }
}
