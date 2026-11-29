package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.Arrays;
import java.util.List;

public class SingletonList_containsAll_9_STest {

    @Test
    public void testContainsAll() {
        // Create a SingletonList containing a single element "a"
        SingletonList<String> list = new SingletonList<>("a");

        // 1. Empty collection – according to the current implementation this returns false
        assertFalse(list.containsAll(Collections.emptyList()));

        // 2. Collection containing the same single element – should return true
        assertTrue(list.containsAll(Collections.singleton("a")));

        // 3. Collection containing the same element multiple times – returns false (size > 1)
        List<String> duplicate = Arrays.asList("a", "a");
        assertFalse(list.containsAll(duplicate));

        // 4. Collection containing a different element – should return false
        assertFalse(list.containsAll(Collections.singleton("b")));

        // 5. Collection containing both the matching and a non‑matching element – should return false
        List<String> mixed = Arrays.asList("a", "b");
        assertFalse(list.containsAll(mixed));

        // 6. Null collection – should throw NullPointerException
        try {
            list.containsAll(null);
            fail("Expected NullPointerException when passing null to containsAll");
        } catch (NullPointerException expected) {
            // Expected exception
        }
    }
}
