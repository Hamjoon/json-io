package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Collections;
import java.util.Map;

public class SingletonMap_hashCode_14_STest {

    @Test
    public void testHashCode() {
        // Create two SingletonMap instances with identical key/value pairs
        SingletonMap<String, Integer> map1 = new SingletonMap<>("key", 42);
        SingletonMap<String, Integer> map2 = new SingletonMap<>("key", 42);

        // Create a third SingletonMap with a different entry
        SingletonMap<String, Integer> map3 = new SingletonMap<>("differentKey", 99);

        // Hash code must be consistent across multiple invocations
        int firstHash = map1.hashCode();
        assertEquals("Hash code should be consistent", firstHash, map1.hashCode());

        // Equal maps must have equal hash codes
        assertThat("Maps with same entry should have same hashCode",
                map1.hashCode(), Matchers.is(map2.hashCode()));

        // Different maps should (very likely) have different hash codes
        assertThat("Maps with different entries should have different hashCodes",
                map1.hashCode(), Matchers.not(map3.hashCode()));

        // Verify that SingletonMap's hashCode matches the standard Collections.singletonMap implementation
        Map<String, Integer> javaSingleton = Collections.singletonMap("key", 42);
        assertEquals("SingletonMap hashCode should match Collections.singletonMap hashCode",
                javaSingleton.hashCode(), map1.hashCode());
    }
}
