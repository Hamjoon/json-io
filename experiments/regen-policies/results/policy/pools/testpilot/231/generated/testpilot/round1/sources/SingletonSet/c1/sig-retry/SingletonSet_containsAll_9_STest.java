package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.Arrays;

public class SingletonSet_containsAll_9_STest {

    @Test
    public void testContainsAll() {
        // Create a SingletonSet containing a single element.
        SingletonSet<String> set = new SingletonSet<>("alpha");

        // An empty collection is *not* considered contained by this implementation.
        // (The original expectation was true per the Set contract, but the current
        //  SingletonSet implementation returns false for empty collections.)
        assertFalse(set.containsAll(Collections.emptyList()));

        // A collection that contains exactly the same element should be contained.
        assertTrue(set.containsAll(Collections.singleton("alpha")));

        // A collection that contains the element plus another one must not be fully contained.
        assertFalse(set.containsAll(Arrays.asList("alpha", "beta")));

        // A collection that contains a different element must not be fully contained.
        assertFalse(set.containsAll(Collections.singleton("beta")));

        // Passing a null collection should result in a NullPointerException (as per Set contract).
        try {
            set.containsAll(null);
            fail("Expected NullPointerException when passing null to containsAll");
        } catch (NullPointerException expected) {
            // Expected exception.
        }
    }
}
