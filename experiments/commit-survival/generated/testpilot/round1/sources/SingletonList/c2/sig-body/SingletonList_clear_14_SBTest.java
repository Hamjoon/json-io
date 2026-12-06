package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;

/**
 * Tests the {@code clear()} method of {@link SingletonList}.
 * The method is expected to always throw {@link UnsupportedOperationException}.
 */
public class SingletonList_clear_14_SBTest {

    @Test(expected = UnsupportedOperationException.class)
    public void testClear() {
        // Create a SingletonList with a sample element.
        SingletonList<String> list = new SingletonList<>("sample");

        // The clear operation is not supported and must throw the exception.
        list.clear();
    }
}
