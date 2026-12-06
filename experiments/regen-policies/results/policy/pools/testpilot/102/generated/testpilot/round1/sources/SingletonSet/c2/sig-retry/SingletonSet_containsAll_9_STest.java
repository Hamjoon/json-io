package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SingletonSet_containsAll_9_STest {

    @Test
    public void testContainsAll() {
        // Create a SingletonSet containing a single element
        SingletonSet<String> set = new SingletonSet<>("foo");

        // 1. Empty collection -> should return false (SingletonSet's current behaviour)
        Collection<String> empty = Collections.emptyList();
        assertFalse("containsAll should return false for empty collection (as implemented)", set.containsAll(empty));

        // 2. Collection containing exactly the same element -> true
        Collection<String> same = Arrays.asList("foo");
        assertTrue("containsAll should return true when collection contains the sole element", set.containsAll(same));

        // 3. Collection containing the element plus another different element -> false
        Collection<String> extra = Arrays.asList("foo", "bar");
        assertFalse("containsAll should return false when collection contains an extra element", set.containsAll(extra));

        // 4. Collection containing only a different element -> false
        Collection<String> different = Arrays.asList("bar");
        assertFalse("containsAll should return false when collection does not contain the sole element", set.containsAll(different));

        // 5. Collection containing duplicates of the sole element -> true
        Collection<String> duplicates = Arrays.asList("foo", "foo", "foo");
        assertTrue("containsAll should return true when collection contains only duplicates of the sole element", set.containsAll(duplicates));

        // 6. Null collection should throw NullPointerException
        try {
            set.containsAll(null);
            fail("containsAll(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
