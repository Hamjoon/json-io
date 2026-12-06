package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class SingletonMap_putAll_8_STest {

    @Test
    public void testPutAll() {
        // initial singleton map with one entry
        SingletonMap<String, Integer> singleton = new SingletonMap<>("a", 1);
        assertEquals(1, singleton.size());
        assertEquals(Integer.valueOf(1), singleton.get("a"));

        // putAll with an empty map should leave the singleton unchanged
        singleton.putAll(Collections.emptyMap());
        assertEquals(1, singleton.size());
        assertEquals(Integer.valueOf(1), singleton.get("a"));

        // putAll with a single‑entry map should replace the existing entry
        Map<String, Integer> singleEntry = new HashMap<>();
        singleEntry.put("b", 2);
        singleton.putAll(singleEntry);
        assertEquals(1, singleton.size());
        assertNull(singleton.get("a"));
        assertEquals(Integer.valueOf(2), singleton.get("b"));

        // putAll with more than one entry should throw IllegalArgumentException
        Map<String, Integer> multiEntry = new HashMap<>();
        multiEntry.put("c", 3);
        multiEntry.put("d", 4);
        try {
            singleton.putAll(multiEntry);
            fail("Expected IllegalArgumentException when putting multiple entries into SingletonMap");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        // after the exception the map should remain unchanged (still only "b" -> 2)
        assertEquals(1, singleton.size());
        assertEquals(Integer.valueOf(2), singleton.get("b"));
    }
}
