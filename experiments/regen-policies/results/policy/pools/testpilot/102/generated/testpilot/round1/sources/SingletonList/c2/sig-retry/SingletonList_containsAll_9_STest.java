package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.Arrays;

public class SingletonList_containsAll_9_STest {

    @Test
    public void testContainsAll() {
        // Singleton list with a non‑null element
        SingletonList<String> list = new SingletonList<>("a");

        // Empty collection – according to the current SingletonList implementation,
        // containsAll returns false for an empty collection.
        assertFalse("containsAll on empty collection must be false (current implementation)", 
                    list.containsAll(Collections.emptyList()));

        // Collection containing exactly the same element
        assertTrue("containsAll with matching single element must be true", 
                   list.containsAll(Collections.singleton("a")));

        // Collection containing a different element
        assertFalse("containsAll with non‑matching element must be false", 
                    list.containsAll(Collections.singleton("b")));

        // Collection containing the matching element plus another non‑matching element
        assertFalse("containsAll with mixed matching/non‑matching elements must be false", 
                    list.containsAll(Arrays.asList("a", "b")));

        // Collection with duplicate matching elements – should still be true
        assertTrue("containsAll with duplicate matching elements must be true", 
                   list.containsAll(Arrays.asList("a", "a")));

        // Singleton list with a null element
        SingletonList<Object> nullList = new SingletonList<>(null);

        // Collection containing null – should be true
        assertTrue("containsAll with null element must be true", 
                   nullList.containsAll(Collections.singleton(null)));

        // Collection containing a non‑null element – should be false
        assertFalse("containsAll with non‑null element against null list must be false", 
                    nullList.containsAll(Collections.singleton("x")));
    }
}
