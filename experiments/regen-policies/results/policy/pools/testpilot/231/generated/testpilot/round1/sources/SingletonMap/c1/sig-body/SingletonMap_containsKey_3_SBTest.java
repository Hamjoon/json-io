package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_containsKey_3_SBTest {

    @Test
    public void testContainsKey() {
        // Empty map should not contain any key
        SingletonMap<String, Integer> empty = new SingletonMap<>();
        assertFalse("Empty map should not contain any key", empty.containsKey("any"));

        // Map with a single entry
        SingletonMap<String, Integer> map = new SingletonMap<>("test", 42);
        assertTrue("Map should contain its own key", map.containsKey("test"));
        assertTrue("Map should contain an equal key instance", map.containsKey(new String("test")));
        assertFalse("Map should not contain a different key", map.containsKey("different"));
        assertFalse("Map should not contain null key", map.containsKey(null));
    }
}
