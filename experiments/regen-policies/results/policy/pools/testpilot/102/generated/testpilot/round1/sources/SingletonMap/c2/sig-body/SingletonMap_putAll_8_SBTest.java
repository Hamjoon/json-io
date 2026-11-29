package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

public class SingletonMap_putAll_8_SBTest {

    @Test(expected = UnsupportedOperationException.class)
    public void testPutAll() {
        // Arrange: create a SingletonMap with a single entry
        SingletonMap<String, Integer> singletonMap = new SingletonMap<>("key", 1);

        // Act: attempt to add a collection of entries via putAll
        Map<String, Integer> otherMap = new HashMap<>();
        otherMap.put("anotherKey", 2);
        otherMap.put("yetAnotherKey", 3);

        // This call must throw UnsupportedOperationException
        singletonMap.putAll(otherMap);
    }
}
