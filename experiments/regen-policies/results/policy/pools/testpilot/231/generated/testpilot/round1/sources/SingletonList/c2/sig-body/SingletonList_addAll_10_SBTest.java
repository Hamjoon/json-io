package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;

/**
 * Tests the {@code addAll} method of {@link SingletonList}.
 * The method is expected to always throw {@link UnsupportedOperationException}
 * because a {@code SingletonList} cannot be modified.
 */
public class SingletonList_addAll_10_SBTest {

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAll() {
        // Arrange: create a SingletonList with a single element.
        SingletonList<String> list = new SingletonList<>("only");

        // Act: attempt to add a collection of elements.
        // This should throw UnsupportedOperationException.
        list.addAll(Collections.singletonList("extra"));
    }
}
