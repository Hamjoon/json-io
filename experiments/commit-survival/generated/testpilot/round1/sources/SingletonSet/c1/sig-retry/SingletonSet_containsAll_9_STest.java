package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SingletonSet_containsAll_9_STest {

    @Test
    public void testContainsAll() {
        // Create a SingletonSet containing the element "alpha"
        SingletonSet<String> singleton = new SingletonSet<>("alpha");

        // 1. Empty collection should NOT be contained (current SingletonSet behavior)
        assertFalse("Empty collection should NOT be contained", singleton.containsAll(Collections.emptyList()));

        // 2. Collection containing exactly the same element
        List<String> sameElement = Collections.singletonList("alpha");
        assertTrue("Collection with the same single element should be contained", singleton.containsAll(sameElement));

        // 3. Collection containing the same element multiple times
        List<String> repeatedSame = Arrays.asList("alpha", "alpha", "alpha");
        assertTrue("Collection with repeated same element should be contained", singleton.containsAll(repeatedSame));

        // 4. Collection containing a different element
        List<String> differentElement = Collections.singletonList("beta");
        assertFalse("Collection with a different element should NOT be contained", singleton.containsAll(differentElement));

        // 5. Collection containing both the same and a different element
        List<String> mixed = Arrays.asList("alpha", "beta");
        assertFalse("Collection with mixed elements should NOT be contained", singleton.containsAll(mixed));

        // 6. Null collection should throw NullPointerException (as per Set contract)
        try {
            singleton.containsAll(null);
            fail("Expected NullPointerException when passing null collection");
        } catch (NullPointerException expected) {
            // expected behavior
        }
    }
}
