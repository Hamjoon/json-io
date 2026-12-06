package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_size_1_STest {

    @Test
    public void testSize() {
        // Arrange: create a SingletonMap with a single key/value pair
        String key = "testKey";
        Integer value = 42;
        SingletonMap<String, Integer> map = new SingletonMap<>(key, value);

        // Act: retrieve the size
        int size = map.size();

        // Assert: size must be exactly 1
        assertEquals("SingletonMap should report size of 1", 1, size);
    }
}
