package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_hashCode_14_STest {

    @Test
    public void testHashCode() {
        // Create two SingletonMap instances with identical key/value pairs
        SingletonMap<String, Integer> map1 = new SingletonMap<>("key", 42);
        SingletonMap<String, Integer> map2 = new SingletonMap<>("key", 42);

        // Their hash codes must be equal (consistent with equals contract)
        assertEquals("Hash codes of maps with identical entries should be equal",
                map1.hashCode(), map2.hashCode());

        // Repeated calls must return the same value
        int firstCall = map1.hashCode();
        int secondCall = map1.hashCode();
        assertEquals("Hash code should be stable across multiple invocations",
                firstCall, secondCall);

        // Create a map with a different entry
        SingletonMap<String, Integer> map3 = new SingletonMap<>("differentKey", 99);

        // Its hash code should differ from the first map's hash code
        // (while hash collisions are theoretically possible, using distinct
        //  simple values makes a collision extremely unlikely)
        assertNotEquals("Hash codes of maps with different entries should differ",
                map1.hashCode(), map3.hashCode());
    }
}
