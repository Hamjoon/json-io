package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.assertThrows;

/**
 * Tests for {@link SingletonList#add(int, Object)}.
 */
public class SingletonList_add_17_STest {

    @Test
    public void testAdd() {
        // Create a SingletonList containing a single element.
        SingletonList<String> list = new SingletonList<>("first");

        // The list is immutable – any attempt to add an element must throw
        // UnsupportedOperationException regardless of the index.
        assertThrows(UnsupportedOperationException.class,
                () -> list.add(0, "second"));

        // Adding at an index beyond the current size also throws
        // UnsupportedOperationException because the operation is not supported
        // before any index‑range validation is performed.
        assertThrows(UnsupportedOperationException.class,
                () -> list.add(2, "third"));
    }
}
