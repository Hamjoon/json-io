package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SingletonSet_containsAll_9_STest {

    @Test
    public void testContainsAll() {
        // Create a SingletonSet containing a single element "a"
        SingletonSet<String> set = new SingletonSet<>("a");

        // Empty collection – according to the current SingletonSet implementation,
        // containsAll returns false for an empty collection.
        Collection<String> empty = Collections.emptyList();
        assertFalse(set.containsAll(empty));

        // Collection containing exactly the element – should return true
        assertTrue(set.containsAll(Arrays.asList("a")));

        // Collection containing the element multiple times – should return false
        // (SingletonSet expects a collection of size 1)
        assertFalse(set.containsAll(Arrays.asList("a", "a")));

        // Collection containing the element plus another different element – should return false
        assertFalse(set.containsAll(Arrays.asList("a", "b")));

        // Collection containing only a different element – should return false
        assertFalse(set.containsAll(Arrays.asList("b")));

        // Passing null should throw NullPointerException
        try {
            set.containsAll(null);
            fail("Expected NullPointerException when passing null collection");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
