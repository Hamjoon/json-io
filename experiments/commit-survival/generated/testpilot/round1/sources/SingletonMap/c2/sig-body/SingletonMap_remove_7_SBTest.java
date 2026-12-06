package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_remove_7_SBTest {

    @Test
    public void testRemove() {
        // Create a SingletonMap with a single entry.
        SingletonMap<String, Integer> map = new SingletonMap<>("key", 123);

        try {
            // Attempt to remove the entry – should throw UnsupportedOperationException.
            map.remove("key");
            fail("Expected UnsupportedOperationException to be thrown");
        } catch (UnsupportedOperationException e) {
            // Verify the exception message matches the implementation.
            assertEquals("Cannot remove item from SingletonMap", e.getMessage());
        }
    }
}
