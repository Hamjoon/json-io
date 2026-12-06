package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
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
        // UnsupportedOperationException regardless of the index (as long as the
        // index is within the current size).
        assertThrows(UnsupportedOperationException.class,
                () -> list.add(0, "second"));

        // Adding at an index beyond the current size should be reported as an
        // IndexOutOfBoundsException before the UnsupportedOperationException
        // check (the contract of List.add specifies this order of validation).
        assertThrows(IndexOutOfBoundsException.class,
                () -> list.add(2, "third"));
    }
}
