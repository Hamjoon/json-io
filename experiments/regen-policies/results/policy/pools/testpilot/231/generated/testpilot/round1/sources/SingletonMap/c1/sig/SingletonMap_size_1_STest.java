package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_size_1_STest {

    @Test
    public void testSize() {
        // Arrange: create a SingletonMap with a single key/value pair
        SingletonMap<String, Integer> map = new SingletonMap<>("testKey", 123);

        // Act: retrieve the size
        int size = map.size();

        // Assert: the size must be exactly 1 for a singleton map
        assertEquals("SingletonMap should report size 1 when it contains a single entry", 1, size);
    }
}
