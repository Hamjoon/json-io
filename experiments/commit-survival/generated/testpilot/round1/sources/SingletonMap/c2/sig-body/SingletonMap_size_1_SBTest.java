package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_size_1_SBTest {

    @Test
    public void testSize() {
        // 1. Empty SingletonMap should report size 0
        SingletonMap emptyMap = new SingletonMap();
        assertEquals("Empty map should have size 0", 0, emptyMap.size());

        // 2. SingletonMap created with a key/value pair should report size 1
        SingletonMap populatedMap = new SingletonMap("myKey", "myValue");
        assertEquals("Map with one entry should have size 1", 1, populatedMap.size());

        // 3. Adding an entry to an initially empty map should also result in size 1
        SingletonMap dynamicMap = new SingletonMap();
        dynamicMap.put("anotherKey", 123);
        assertEquals("Map after put should have size 1", 1, dynamicMap.size());
    }
}
