package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collection;
import java.util.Collections;

/**
 * Tests for {@link SingletonList#removeAll(Collection)}.
 * <p>
 * {@code SingletonList} is immutable – attempts to remove elements should
 * result in an {@link UnsupportedOperationException}. This test verifies that
 * behaviour and also checks that the list remains unchanged after the failed
 * operation.
 */
public class SingletonList_removeAll_12_STest {

    @Test
    public void testRemoveAllThrowsUnsupportedOperationException() {
        // 1. Attempt to remove the sole element – should throw UnsupportedOperationException.
        SingletonList<String> list = new SingletonList<>("foo");
        Collection<String> containsFoo = Collections.singleton("foo");

        try {
            list.removeAll(containsFoo);
            fail("removeAll should throw UnsupportedOperationException for immutable SingletonList");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Verify the list is still intact.
        assertFalse("List should still contain its element after failed removal", list.isEmpty());
        assertEquals("Size should remain 1 after failed removal", 1, list.size());

        // 2. Attempt to remove again with the same collection – still throws.
        try {
            list.removeAll(containsFoo);
            fail("removeAll should continue to throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // 3. Attempt to remove with a collection that does NOT contain the element.
        SingletonList<String> list2 = new SingletonList<>("bar");
        Collection<String> doesNotContainBar = Collections.singleton("baz");

        try {
            list2.removeAll(doesNotContainBar);
            fail("removeAll should throw UnsupportedOperationException even when collection does not contain the element");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Verify list2 is still unchanged.
        assertFalse("List2 should still contain its element after failed removal", list2.isEmpty());
        assertEquals("Size of list2 should remain 1", 1, list2.size());

        // 4. removeAll with null should throw NullPointerException (as per contract) before
        // the UnsupportedOperationException check.
        try {
            list2.removeAll(null);
            fail("removeAll(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}
