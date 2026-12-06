package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_containsKey_3_SBTest {

    @Test
    public void testContainsKey() {
        // Create a SingletonMap with a known key/value pair
        SingletonMap<String, Integer> map = new SingletonMap<>("expectedKey", 42);

        // The map should report that it contains the exact key it was created with
        assertTrue("Map should contain the key it was initialized with", map.containsKey("expectedKey"));

        // It should not contain a different key
        assertFalse("Map should not contain a key that was never added", map.containsKey("differentKey"));

        // It should also work with a different String instance that is equal to the stored key
        String anotherInstance = new String("expectedKey");
        assertTrue("Map should contain a key that is equal (via equals) to the stored key", map.containsKey(anotherInstance));

        // Null should never be considered a contained key (unless the map was initialized with null,
        // which SingletonMap does not allow – the key would be UNINITIALIZED)
        assertFalse("Map should not contain null as a key", map.containsKey(null));
    }
}
