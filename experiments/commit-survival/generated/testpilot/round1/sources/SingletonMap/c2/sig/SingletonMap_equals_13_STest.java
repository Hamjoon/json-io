package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

public class SingletonMap_equals_13_STest {

    @Test
    public void testEquals() {
        // SingletonMap instance
        SingletonMap<String, Integer> singleton = new SingletonMap<>("key", 42);

        // Equal to another SingletonMap with same entry
        SingletonMap<String, Integer> sameSingleton = new SingletonMap<>("key", 42);
        assertTrue("SingletonMap should be equal to another SingletonMap with same entry",
                singleton.equals(sameSingleton));

        // Not equal to a SingletonMap with different key
        SingletonMap<String, Integer> diffKeySingleton = new SingletonMap<>("otherKey", 42);
        assertFalse("SingletonMap should not be equal when keys differ",
                singleton.equals(diffKeySingleton));

        // Not equal to a SingletonMap with different value
        SingletonMap<String, Integer> diffValueSingleton = new SingletonMap<>("key", 99);
        assertFalse("SingletonMap should not be equal when values differ",
                singleton.equals(diffValueSingleton));

        // Equal to a regular Map with the same single entry
        Map<String, Integer> hashMapSame = new HashMap<>();
        hashMapSame.put("key", 42);
        assertTrue("SingletonMap should be equal to a Map containing the same entry",
                singleton.equals(hashMapSame));

        // Not equal to a regular Map with a different entry
        Map<String, Integer> hashMapDiff = new HashMap<>();
        hashMapDiff.put("key", 99);
        assertFalse("SingletonMap should not be equal to a Map with a different value",
                singleton.equals(hashMapDiff));

        // Not equal to null
        assertFalse("SingletonMap should not be equal to null", singleton.equals(null));

        // Not equal to an object of a different type
        assertFalse("SingletonMap should not be equal to an object of a different type",
                singleton.equals("some string"));
    }
}
