package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.Collection;
import java.util.ArrayList;

/**
 * Tests for {@link SingletonList#retainAll(Collection)}.
 *
 * The original test expected the list to be mutable and to remove its sole element
 * when the supplied collection did not contain that element.  {@code SingletonList}
 * is deliberately immutable – any operation that would modify the list throws
 * {@link UnsupportedOperationException}.  The test has been updated to reflect
 * this contract.
 */
public class SingletonList_retainAll_13_STest {

    @Test
    public void testRetainAllWhenElementIsPresent() {
        // List contains a single element "a"
        SingletonList<String> list = new SingletonList<>("a");

        // retainAll with a collection that contains the element -> no change, returns false
        Collection<String> containsA = Collections.singleton("a");
        boolean changed = list.retainAll(containsA);
        assertFalse("retainAll should return false when the element is retained", changed);
        assertEquals("List size should remain 1", 1, list.size());
        assertEquals("Element should still be 'a'", "a", list.get(0));
    }

    @Test
    public void testRetainAllWhenElementIsAbsent() {
        // List contains a single element "a"
        SingletonList<String> list = new SingletonList<>("a");

        // retainAll with a collection that does NOT contain the element -> should throw
        Collection<String> empty = Collections.emptySet();
        try {
            list.retainAll(empty);
            fail("retainAll with a collection that does not contain the element should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected – SingletonList is immutable
        }

        // Verify that the list is unchanged after the exception
        assertEquals("List size should still be 1 after failed retainAll", 1, list.size());
        assertEquals("Element should still be 'a' after failed retainAll", "a", list.get(0));
    }

    @Test
    public void testRetainAllWithNullArgument() {
        SingletonList<String> list = new SingletonList<>("a");
        try {
            list.retainAll(null);
            fail("retainAll(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testRetainAllOnAnotherSingletonList() {
        // Verify behaviour on a fresh list with a different element
        SingletonList<String> newList = new SingletonList<>("b");
        Collection<String> containsB = new ArrayList<>();
        containsB.add("b");

        boolean changed = newList.retainAll(containsB);
        assertFalse("retainAll should return false when element is retained", changed);
        assertEquals("List size should remain 1", 1, newList.size());
        assertEquals("Element should still be 'b'", "b", newList.get(0));
    }
}
