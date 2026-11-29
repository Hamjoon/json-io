package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.List;
import java.util.ArrayList;

/**
 * Tests for {@link SingletonSet#retainAll(java.util.Collection)}.
 */
public class SingletonSet_retainAll_11_STest {

    @Test
    public void testRetainAll() {
        // Create a SingletonSet containing a single element.
        SingletonSet<String> set = new SingletonSet<>("foo");

        // Case 1: the collection supplied contains the element.
        List<String> containing = new ArrayList<>();
        containing.add("foo");
        boolean changedWhenContained = set.retainAll(containing);

        // retainAll should report no change and the set should still contain the element.
        assertFalse("retainAll should return false when the element is retained", changedWhenContained);
        assertEquals("Set size should remain 1 when element is retained", 1, set.size());
        assertTrue("Set should still contain the original element", set.contains("foo"));

        // Case 2: the collection supplied does NOT contain the element.
        List<String> notContaining = Collections.emptyList();
        boolean changedWhenNotContained = set.retainAll(notContaining);

        // retainAll should report a change and the set should become empty.
        assertTrue("retainAll should return true when the element is removed", changedWhenNotContained);
        assertEquals("Set size should be 0 after element removal", 0, set.size());
        assertTrue("Set should be empty after element removal", set.isEmpty());
    }
}
