package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link SingletonMap#putAll(Map)}.
 */
public class SingletonMap_putAll_8_SBTest {

    @Test
    public void testPutAll() {
        // Arrange: a SingletonMap with a single entry
        SingletonMap<String, Integer> singleton = new SingletonMap<>("key1", 100);

        // A map containing a different entry that we will try to add
        Map<String, Integer> other = new HashMap<>();
        other.put("key2", 200);

        // Act & Assert: putAll must throw UnsupportedOperationException
        try {
            singleton.putAll(other);
            fail("Expected UnsupportedOperationException to be thrown");
        } catch (UnsupportedOperationException e) {
            // expected path – nothing to do
        }

        // Verify that the original entry is still present and unchanged
        assertEquals(Integer.valueOf(100), singleton.get("key1"));
        assertNull(singleton.get("key2"));
        assertEquals(1, singleton.size());
    }
}
