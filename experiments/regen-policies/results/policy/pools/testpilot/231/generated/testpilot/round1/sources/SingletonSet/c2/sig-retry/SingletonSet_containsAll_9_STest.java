package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.ArrayList;
import java.util.List;
import java.util.Collection;

/**
 * Tests for {@link SingletonSet#containsAll(Collection)}.
 */
public class SingletonSet_containsAll_9_STest {

    @Test
    public void testContainsAll() {
        // Create a singleton set containing the element "foo"
        SingletonSet<String> set = new SingletonSet<>("foo");

        // 1. Empty collection – should be false (current implementation returns false)
        assertFalse("Empty collection should not be contained (per current implementation)", 
                    set.containsAll(Collections.emptyList()));

        // 2. Collection containing exactly the same element
        assertTrue("Same single element should be contained",
                set.containsAll(Collections.singleton("foo")));

        // 3. Collection containing the same element multiple times
        List<String> dup = new ArrayList<>();
        dup.add("foo");
        dup.add("foo");
        assertTrue("Duplicate of the same element should be contained", set.containsAll(dup));

        // 4. Collection containing a different element – should be false
        assertFalse("Different element should not be contained",
                set.containsAll(Collections.singleton("bar")));

        // 5. Collection containing both the correct element and an extra one – should be false
        List<String> mixed = new ArrayList<>();
        mixed.add("foo");
        mixed.add("bar");
        assertFalse("Mixed collection should not be fully contained", set.containsAll(mixed));

        // 6. Null collection – should throw NullPointerException
        try {
            set.containsAll(null);
            fail("Expected NullPointerException when collection is null");
        } catch (NullPointerException expected) {
            // Expected exception
        }
    }
}
