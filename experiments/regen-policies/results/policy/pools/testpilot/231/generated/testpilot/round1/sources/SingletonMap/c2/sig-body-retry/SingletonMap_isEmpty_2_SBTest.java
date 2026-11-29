package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_isEmpty_2_SBTest {

    @Test
    public void testIsEmpty() {
        // A freshly created SingletonMap should be empty.
        SingletonMap<String, String> map = new SingletonMap<>();
        assertTrue("Newly created map must be empty", map.isEmpty());

        // After inserting a single entry, the map must no longer be empty.
        map.put("key", "value");
        assertFalse("Map should not be empty after a put()", map.isEmpty());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveIsUnsupported() {
        // SingletonMap does not support removal of its sole entry.
        SingletonMap<String, String> map = new SingletonMap<>();
        map.put("key", "value");
        // This call must throw UnsupportedOperationException.
        map.remove("key");
    }
}
