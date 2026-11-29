package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collection;
import java.util.Collections;
import java.util.ArrayList;

/**
 * Tests for {@link SingletonSet#retainAll(Collection)}.
 *
 * The {@link SingletonSet} is immutable – any operation that would modify the
 * set (including {@code retainAll} that would remove the sole element) must
 * throw {@link UnsupportedOperationException}.  The test therefore verifies
 * that:
 * <ul>
 *   <li>When the supplied collection contains the element, {@code retainAll}
 *       returns {@code false} and the set remains unchanged.</li>
 *   <li>When the supplied collection does not contain the element, {@code retainAll}
 *       throws {@code UnsupportedOperationException} and the set is still
 *       unchanged.</li>
 * </ul>
 */
public class SingletonSet_retainAll_11_STest {

    @Test
    public void testRetainAllWhenCollectionContainsElement() {
        // Create a singleton set containing a single element.
        SingletonSet<String> set = new SingletonSet<>("alpha");

        // Collection that contains the element – retainAll should NOT modify the set.
        Collection<String> containing = Collections.singleton("alpha");
        boolean changed = set.retainAll(containing);

        assertFalse("retainAll should return false when the element is retained", changed);
        assertEquals("Set should still contain the original element", 1, set.size());
        assertTrue("Set should still contain 'alpha'", set.contains("alpha"));
    }

    @Test
    public void testRetainAllWhenCollectionDoesNotContainElement() {
        // Create a singleton set containing a single element.
        SingletonSet<String> set = new SingletonSet<>("alpha");

        // Collection that does NOT contain the element – retainAll must throw
        // UnsupportedOperationException because the set is immutable.
        Collection<String> notContaining = new ArrayList<>(); // empty collection

        UnsupportedOperationException thrown = assertThrows(
                UnsupportedOperationException.class,
                () -> set.retainAll(notContaining));

        assertEquals("Cannot modify singleton set", thrown.getMessage());

        // The set must remain unchanged after the failed operation.
        assertFalse("Set should not be empty after failed retainAll", set.isEmpty());
        assertEquals("Set size should still be 1 after failed retainAll", 1, set.size());
        assertTrue("Set should still contain 'alpha' after failed retainAll", set.contains("alpha"));
    }
}
