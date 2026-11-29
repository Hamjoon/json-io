package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import java.util.Collections;

/**
 * Tests for {@link SingletonList#addAll(java.util.Collection)}.
 */
public class SingletonList_addAll_10_SBTest {

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAll() {
        // Arrange: a SingletonList containing a single element
        SingletonList<Integer> list = new SingletonList<>(1);

        // Act: attempt to add a collection of elements
        list.addAll(Collections.singletonList(2));

        // The expected exception is declared on the @Test annotation,
        // so no further assertions are required.
    }
}
