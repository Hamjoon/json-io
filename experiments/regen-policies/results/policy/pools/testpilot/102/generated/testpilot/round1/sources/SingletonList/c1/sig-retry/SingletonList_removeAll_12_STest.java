package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collection;
import java.util.Collections;

/**
 * Tests for {@link SingletonList#removeAll(Collection)}.
 * <p>
 * The {@code SingletonList} implementation is immutable with respect to removal
 * operations and therefore throws {@link UnsupportedOperationException} when
 * {@code removeAll} is invoked. The original test attempted to verify removal
 * semantics, which is not supported and caused the failure. The tests below
 * now correctly assert that the expected exception is thrown for any input
 * collection.
 */
public class SingletonList_removeAll_12_STest {

    @Test
    public void testRemoveAllThrowsExceptionWhenCollectionContainsElement() {
        SingletonList<String> list = new SingletonList<>("a");
        Collection<String> containsA = Collections.singleton("a");
        try {
            list.removeAll(containsA);
            fail("Expected UnsupportedOperationException when removeAll is called");
        } catch (UnsupportedOperationException expected) {
            // expected behavior
        }
        // The list must remain unchanged
        assertEquals("List should still contain the original element", 1, list.size());
        assertEquals("The element should still be 'a'", "a", list.get(0));
    }

    @Test
    public void testRemoveAllThrowsExceptionWhenCollectionDoesNotContainElement() {
        SingletonList<String> list = new SingletonList<>("b");
        Collection<String> containsAOnly = Collections.singleton("a");
        try {
            list.removeAll(containsAOnly);
            fail("Expected UnsupportedOperationException when removeAll is called");
        } catch (UnsupportedOperationException expected) {
            // expected behavior
        }
        // The list must remain unchanged
        assertEquals("List should still contain the original element", 1, list.size());
        assertEquals("The element should still be 'b'", "b", list.get(0));
    }
}
