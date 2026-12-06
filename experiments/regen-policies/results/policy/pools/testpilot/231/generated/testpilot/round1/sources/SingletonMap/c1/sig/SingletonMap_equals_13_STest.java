package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

public class SingletonMap_equals_13_STest {

    @Test
    public void testEquals() {
        // Create a SingletonMap instance
        SingletonMap<String, Integer> singleton = new SingletonMap<>("key", 42);

        // 1. Equality with itself
        assertTrue("SingletonMap should be equal to itself", singleton.equals(singleton));

        // 2. Equality with another SingletonMap having the same entry
        SingletonMap<String, Integer> sameSingleton = new SingletonMap<>("key", 42);
        assertTrue("SingletonMap should be equal to another SingletonMap with same entry", singleton.equals(sameSingleton));
        // also test symmetry
        assertTrue("Symmetry: other SingletonMap should be equal to this one", sameSingleton.equals(singleton));

        // 3. Equality with a regular Map containing the same single entry
        Map<String, Integer> hashMap = new HashMap<>();
        hashMap.put("key", 42);
        assertTrue("SingletonMap should be equal to a regular Map with the same entry", singleton.equals(hashMap));
        // and the reverse (Map's equals should also consider the SingletonMap equal)
        assertTrue("Regular Map should be equal to SingletonMap with same entry", hashMap.equals(singleton));

        // 4. Inequality with a SingletonMap having a different key
        SingletonMap<String, Integer> diffKey = new SingletonMap<>("different", 42);
        assertFalse("SingletonMap should not be equal when keys differ", singleton.equals(diffKey));

        // 5. Inequality with a SingletonMap having a different value
        SingletonMap<String, Integer> diffValue = new SingletonMap<>("key", 99);
        assertFalse("SingletonMap should not be equal when values differ", singleton.equals(diffValue));

        // 6. Inequality with null
        assertFalse("SingletonMap should not be equal to null", singleton.equals(null));

        // 7. Inequality with an object of a different type
        assertFalse("SingletonMap should not be equal to an object of a different type", singleton.equals("some string"));
    }
}
