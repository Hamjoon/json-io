// Use this package and copy the imports your test needs.
package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_size_1_SBTest {

    @Test
    public void testSize() {
        // Create an empty SingletonMap and verify size is 0
        SingletonMap emptyMap = new SingletonMap();
        assertEquals("Empty map should have size 0", 0, emptyMap.size());

        // Add a single entry and verify size becomes 1
        emptyMap.put("key", "value");
        assertEquals("Map with one entry should have size 1", 1, emptyMap.size());

        // Adding the same key again should not increase size
        emptyMap.put("key", "newValue");
        assertEquals("Updating existing key should keep size at 1", 1, emptyMap.size());
    }
}
