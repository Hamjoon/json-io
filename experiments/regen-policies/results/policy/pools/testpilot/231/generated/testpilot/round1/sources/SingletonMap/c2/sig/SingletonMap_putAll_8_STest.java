package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link SingletonMap#putAll(Map)}.
 */
public class SingletonMap_putAll_8_STest {

    @Test
    public void testPutAll() {
        // -----------------------------------------------------------------
        // Scenario 1: putAll with a single entry map – should store that entry.
        // -----------------------------------------------------------------
        SingletonMap<String, Integer> singleton = new SingletonMap<>();
        Map<String, Integer> oneEntry = new HashMap<>();
        oneEntry.put("key", 42);

        singleton.putAll(oneEntry);

        assertEquals("SingletonMap should contain exactly one entry after putAll with a single entry map",
                     1, singleton.size());
        assertTrue("SingletonMap should contain the key after putAll", singleton.containsKey("key"));
        assertEquals("Value associated with the key should be the one supplied to putAll",
                     Integer.valueOf(42), singleton.get("key"));

        // -----------------------------------------------------------------
        // Scenario 2: putAll with more than one entry – should reject the operation.
        // The expected behaviour of SingletonMap is to throw an IllegalArgumentException
        // when an attempt is made to add more than one entry.
        // -----------------------------------------------------------------
        Map<String, Integer> twoEntries = new HashMap<>();
        twoEntries.put("a", 1);
        twoEntries.put("b", 2);

        try {
            singleton.putAll(twoEntries);
            fail("Expected IllegalArgumentException when putting a map with more than one entry into SingletonMap");
        } catch (IllegalArgumentException expected) {
            // expected path – verify the message mentions the size constraint (optional)
            assertTrue("Exception message should mention singleton restriction",
                       expected.getMessage().toLowerCase().contains("singleton"));
        }

        // Ensure the original entry is still intact after the failed putAll.
        assertEquals("SingletonMap should still contain the original entry after failed putAll",
                     Integer.valueOf(42), singleton.get("key"));
        assertEquals("SingletonMap size should remain unchanged after failed putAll",
                     1, singleton.size());
    }
}
