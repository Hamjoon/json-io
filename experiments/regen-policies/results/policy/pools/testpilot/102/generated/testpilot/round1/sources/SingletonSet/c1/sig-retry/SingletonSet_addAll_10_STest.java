package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SingletonSet_addAll_10_STest {

    @Test
    public void testAddAllUnsupportedOperation() {
        // Create an empty SingletonSet
        SingletonSet<String> set = new SingletonSet<>();

        // 1. Adding an empty collection – should throw UnsupportedOperationException
        try {
            set.addAll(Collections.emptyList());
            fail("Expected UnsupportedOperationException when calling addAll on SingletonSet");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        // 2. Adding a collection with a single element – should throw UnsupportedOperationException
        List<String> one = Collections.singletonList("alpha");
        try {
            set.addAll(one);
            fail("Expected UnsupportedOperationException when calling addAll on SingletonSet");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        // 3. Adding the same element again – should still throw UnsupportedOperationException
        try {
            set.addAll(one);
            fail("Expected UnsupportedOperationException when calling addAll on SingletonSet");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        // 4. Adding a different element – should still throw UnsupportedOperationException
        List<String> different = Collections.singletonList("beta");
        try {
            set.addAll(different);
            fail("Expected UnsupportedOperationException when calling addAll on SingletonSet");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        // 5. Adding a collection with more than one element – should still throw UnsupportedOperationException
        List<String> many = new ArrayList<>();
        many.add("x");
        many.add("y");
        try {
            set.addAll(many);
            fail("Expected UnsupportedOperationException when calling addAll on SingletonSet");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        // Verify that the set is still empty after all failed attempts
        assertEquals("SingletonSet should remain empty after unsupported addAll calls", 0, set.size());
        assertTrue("SingletonSet should contain no elements", set.isEmpty());
    }
}
