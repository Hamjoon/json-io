package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;

/**
 * Tests the {@code remove(Object)} method of {@link SingletonSet}.
 * The method is expected to always throw {@link UnsupportedOperationException}
 * because a singleton set cannot have its sole element removed.
 */
public class SingletonSet_remove_8_SBTest {

    @Test(expected = UnsupportedOperationException.class)
    public void testRemove() {
        // Create a singleton set containing a single element.
        SingletonSet<String> set = new SingletonSet<>("onlyElement");
        // Attempt to remove the element – should throw UnsupportedOperationException.
        set.remove("onlyElement");
    }
}
