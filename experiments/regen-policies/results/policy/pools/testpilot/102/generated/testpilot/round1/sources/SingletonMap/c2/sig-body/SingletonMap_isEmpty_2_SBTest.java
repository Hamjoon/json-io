package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_isEmpty_2_SBTest {

    @Test
    public void testIsEmpty() {
        // Create an empty SingletonMap and verify that it reports being empty
        SingletonMap<String, Integer> emptyMap = new SingletonMap<>();
        assertTrue("A newly created SingletonMap should be empty", emptyMap.isEmpty());

        // Add a single entry and verify that the map is no longer empty
        emptyMap.put("key", 42);
        assertFalse("SingletonMap should not be empty after a put operation", emptyMap.isEmpty());
    }
}
