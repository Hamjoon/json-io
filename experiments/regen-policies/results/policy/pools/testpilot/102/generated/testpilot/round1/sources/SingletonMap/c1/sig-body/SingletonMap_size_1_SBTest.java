package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_size_1_SBTest {

    @Test
    public void testSize() {
        // Empty SingletonMap – should report size 0
        SingletonMap<Object, Object> emptyMap = new SingletonMap<>();
        assertEquals("Empty SingletonMap should have size 0", 0, emptyMap.size());

        // SingletonMap with a single entry – should report size 1
        SingletonMap<String, String> singleEntryMap = new SingletonMap<>("key", "value");
        assertEquals("SingletonMap with one entry should have size 1", 1, singleEntryMap.size());
    }
}
