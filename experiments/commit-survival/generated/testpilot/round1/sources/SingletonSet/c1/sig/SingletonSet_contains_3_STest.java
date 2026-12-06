package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_contains_3_STest {

    @Test
    public void testContains() {
        // Test with a String element
        SingletonSet<String> stringSet = new SingletonSet<>("hello");
        // Direct reference should be found
        assertTrue(stringSet.contains("hello"));
        // An equal but distinct instance should also be found
        assertTrue(stringSet.contains(new String("hello")));
        // Different value should not be found
        assertFalse(stringSet.contains("world"));
        // Null should not be found (SingletonSet does not store null)
        assertFalse(stringSet.contains(null));

        // Test with an Integer element
        SingletonSet<Integer> intSet = new SingletonSet<>(42);
        // Exact value should be found
        assertTrue(intSet.contains(42));
        // Different integer should not be found
        assertFalse(intSet.contains(43));
        // Null should not be found
        assertFalse(intSet.contains(null));
    }
}
