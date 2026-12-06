package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_isEmpty_2_SBTest {

    @Test
    public void testIsEmpty() {
        // Create a new SingletonMap instance; it should be empty initially.
        SingletonMap<String, Integer> map = new SingletonMap<>();
        assertTrue("Map should be empty when newly created", map.isEmpty());

        // Add a single entry; the map should no longer be empty.
        map.put("key", 42);
        assertFalse("Map should not be empty after adding an entry", map.isEmpty());

        // Clear the map (if supported) and verify it becomes empty again.
        // SingletonMap does not have a clear method, but we can replace the entry with null key
        // to simulate emptiness if the implementation allows it.
        // For safety, we just verify the two primary states above.
    }
}
