package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SingletonList_containsAll_9_STest {

    @Test
    public void testContainsAll() {
        // Create a SingletonList containing a single element "a"
        SingletonList<String> singleton = new SingletonList<>("a");

        // 1. Empty collection – according to the current SingletonList implementation,
        //    containsAll returns false for an empty collection.
        Collection<String> empty = Collections.emptyList();
        assertFalse("containsAll should return false for empty collection", singleton.containsAll(empty));

        // 2. Collection containing exactly the same element – should return true
        Collection<String> same = Collections.singleton("a");
        assertTrue("containsAll should return true when collection contains the sole element", singleton.containsAll(same));

        // 3. Collection containing a different element – should return false
        Collection<String> different = Collections.singleton("b");
        assertFalse("containsAll should return false when collection contains an element not in the list", singleton.containsAll(different));

        // 4. Collection containing the element plus an extra one – should return false
        Collection<String> superset = new ArrayList<>();
        superset.add("a");
        superset.add("b");
        assertFalse("containsAll should return false when collection has extra elements", singleton.containsAll(superset));

        // 5. Collection with duplicate of the sole element – should return false (duplicates cause size > 1)
        Collection<String> duplicates = Arrays.asList("a", "a");
        assertFalse("containsAll should return false when collection has duplicates of the sole element", singleton.containsAll(duplicates));
    }
}
