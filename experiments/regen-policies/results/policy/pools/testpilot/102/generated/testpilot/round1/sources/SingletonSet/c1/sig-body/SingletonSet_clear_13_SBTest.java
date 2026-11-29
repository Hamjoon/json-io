package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;

/**
 * Tests the {@code clear()} method of {@link SingletonSet}.
 * The method is expected to throw {@link UnsupportedOperationException}
 * because a singleton set cannot be cleared.
 */
public class SingletonSet_clear_13_SBTest {

    @Test(expected = UnsupportedOperationException.class)
    public void testClear() {
        // Create a singleton set containing a single element.
        SingletonSet<String> set = new SingletonSet<>("element");
        // Attempt to clear it – should throw UnsupportedOperationException.
        set.clear();
    }
}
