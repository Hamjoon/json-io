package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link SingletonList#addAll(int, java.util.Collection)}.
 */
public class SingletonList_addAll_11_SBTest {

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAll() {
        // Arrange: create a SingletonList with a single element.
        SingletonList<String> singleton = new SingletonList<>("first");

        // Act: attempt to add a collection at index 0.
        List<String> toAdd = Collections.singletonList("second");
        singleton.addAll(0, toAdd);

        // The method is expected to throw UnsupportedOperationException,
        // so no further assertions are required.
    }
}
