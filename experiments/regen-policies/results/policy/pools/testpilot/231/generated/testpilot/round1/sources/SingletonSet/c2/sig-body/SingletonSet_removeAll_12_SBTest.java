package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;

/**
 * Tests for {@link SingletonSet#removeAll(java.util.Collection)}.
 */
public class SingletonSet_removeAll_12_SBTest {

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAll() {
        // Create a SingletonSet containing a single element.
        SingletonSet<String> set = new SingletonSet<>("element");

        // Attempt to remove the element via removeAll – should throw UnsupportedOperationException.
        set.removeAll(Collections.singleton("element"));
    }
}
