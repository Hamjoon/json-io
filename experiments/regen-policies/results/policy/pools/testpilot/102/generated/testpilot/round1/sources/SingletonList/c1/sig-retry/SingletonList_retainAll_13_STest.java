package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link SingletonList#retainAll(java.util.Collection)}.
 *
 * The {@code SingletonList} is immutable – attempts to remove its sole element
 * result in an {@link UnsupportedOperationException}.  Therefore the test
 * verifies that:
 * <ul>
 *   <li>When the supplied collection contains the element, {@code retainAll}
 *       returns {@code false} and leaves the list unchanged.</li>
 *   <li>When the supplied collection does not contain the element, {@code retainAll}
 *       throws {@code UnsupportedOperationException} and the list remains unchanged.</li>
 * </ul>
 */
public class SingletonList_retainAll_13_STest {

    @Test
    public void testRetainAllWhenContainingElement() {
        // Create a SingletonList containing a single element.
        String element = "foo";
        SingletonList<String> list = new SingletonList<>(element);

        // The supplied collection contains the element.
        List<String> containing = Collections.singletonList("foo");
        boolean changed = list.retainAll(containing);

        // No change should be reported and the list must stay the same.
        assertFalse("retainAll should return false when the element is retained", changed);
        assertEquals("List size should remain 1 when element is retained", 1, list.size());
        assertEquals("The retained element should still be present", "foo", list.get(0));
    }

    @Test
    public void testRetainAllWhenNotContainingElement() {
        // Create a SingletonList containing a single element.
        String element = "foo";
        SingletonList<String> list = new SingletonList<>(element);

        // The supplied collection does NOT contain the element.
        List<String> notContaining = Collections.singletonList("bar");

        // Since SingletonList is immutable, retainAll must throw UnsupportedOperationException.
        UnsupportedOperationException ex = assertThrows(
                UnsupportedOperationException.class,
                () -> list.retainAll(notContaining)
        );

        assertEquals("Cannot remove items from SingletonList", ex.getMessage());

        // The list must remain unchanged after the exception.
        assertEquals("List size should still be 1 after failed retainAll", 1, list.size());
        assertEquals("The original element should still be present", "foo", list.get(0));
    }
}
