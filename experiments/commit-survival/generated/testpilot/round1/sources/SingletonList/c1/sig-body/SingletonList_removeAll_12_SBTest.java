package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;

/**
 * Tests for {@link SingletonList#removeAll(java.util.Collection)}.
 */
public class SingletonList_removeAll_12_SBTest {

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAll() {
        // Arrange: create a SingletonList containing a single element.
        SingletonList<String> list = new SingletonList<>("element");

        // Act: attempt to remove elements via removeAll – should throw UnsupportedOperationException.
        list.removeAll(Collections.singleton("element"));
    }
}
