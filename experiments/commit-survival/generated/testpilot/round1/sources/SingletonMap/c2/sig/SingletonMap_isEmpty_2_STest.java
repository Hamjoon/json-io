package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_isEmpty_2_STest {

    @Test
    public void testIsEmpty() {
        // Empty SingletonMap (no key/value supplied)
        SingletonMap<String, Integer> emptyMap = new SingletonMap<>();
        assertTrue("SingletonMap created with no entries should be empty", emptyMap.isEmpty());

        // SingletonMap with a single entry
        SingletonMap<String, Integer> singleEntryMap = new SingletonMap<>("key", 42);
        assertFalse("SingletonMap with one entry should not be empty", singleEntryMap.isEmpty());
    }
}
