package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_size_1_STest {

    @Test
    public void testSize() {
        // Arrange: create a SingletonMap with a single entry
        String key = "testKey";
        Integer value = 123;
        SingletonMap<String, Integer> map = new SingletonMap<>(key, value);

        // Act & Assert: size should be 1
        assertEquals("SingletonMap should contain exactly one entry", 1, map.size());

        // Access the entry to ensure size does not change
        assertEquals("Value retrieved should match the stored value", value, map.get(key));
        assertEquals("Size should remain 1 after a get operation", 1, map.size());
    }
}
