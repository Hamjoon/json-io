package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SingletonSet_addAll_10_STest {

    @Test
    public void testAddAll() {
        // Create an empty SingletonSet
        SingletonSet<String> set = new SingletonSet<>();

        // 1. Adding an empty collection – should return false and leave the set unchanged
        assertFalse("addAll on empty collection must return false", set.addAll(Collections.emptyList()));
        assertEquals("Set should still be empty", 0, set.size());

        // 2. Adding a collection with a single element – should succeed
        List<String> one = Collections.singletonList("alpha");
        assertTrue("addAll with one element must return true", set.addAll(one));
        assertEquals("Set should now contain one element", 1, set.size());
        assertTrue("Set must contain the added element", set.contains("alpha"));

        // 3. Adding the same element again – should return false (no change)
        assertFalse("addAll with the same element must return false", set.addAll(one));
        assertEquals("Set size must remain 1", 1, set.size());

        // 4. Adding a different element – should throw IllegalStateException because the set already holds a different value
        List<String> different = Collections.singletonList("beta");
        try {
            set.addAll(different);
            fail("Expected IllegalStateException when adding a different element to a non‑empty SingletonSet");
        } catch (IllegalStateException expected) {
            // expected path
        }

        // 5. Adding a collection with more than one element – should throw IllegalArgumentException
        List<String> many = new ArrayList<>();
        many.add("x");
        many.add("y");
        try {
            set.addAll(many);
            fail("Expected IllegalArgumentException when adding a collection larger than one element");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}
