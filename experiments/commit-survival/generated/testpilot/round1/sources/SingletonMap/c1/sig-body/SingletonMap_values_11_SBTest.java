package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collection;

public class SingletonMap_values_11_SBTest {

    @Test
    public void testValues() {
        // Create an empty SingletonMap and verify that values() returns an empty collection
        SingletonMap<String, Integer> map = new SingletonMap<>();
        Collection<Integer> emptyValues = map.values();
        assertNotNull("values() should never return null", emptyValues);
        assertTrue("Empty map should return an empty collection", emptyValues.isEmpty());

        // Add a single entry and verify that values() returns a singleton collection containing the value
        map.put("key", 42);
        Collection<Integer> singletonValues = map.values();
        assertNotNull("values() should never return null after put", singletonValues);
        assertEquals("Singleton map should contain exactly one value", 1, singletonValues.size());
        assertTrue("Singleton map should contain the inserted value", singletonValues.contains(42));
    }
}
