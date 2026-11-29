package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link SingletonMap#entrySet()}.
 */
public class SingletonMap_entrySet_12_SBTest {

    @Test
    public void testEntrySet() {
        // Create an empty SingletonMap – it should report an empty entry set.
        SingletonMap<String, String> map = new SingletonMap<>();
        Set<Map.Entry<String, String>> emptySet = map.entrySet();
        assertTrue("Entry set should be empty when map is uninitialized", emptySet.isEmpty());

        // Add a single entry using the public Map API.
        map.put("key", "value");

        // Now entrySet must contain exactly one entry.
        Set<Map.Entry<String, String>> singletonSet = map.entrySet();
        assertEquals("Entry set should contain exactly one element after put", 1, singletonSet.size());

        Map.Entry<String, String> entry = singletonSet.iterator().next();
        assertEquals("Entry key should match the inserted key", "key", entry.getKey());
        assertEquals("Entry value should match the inserted value", "value", entry.getValue());

        // Verify that setValue updates the underlying map and returns the old value.
        String oldValue = entry.setValue("newValue");
        assertEquals("setValue should return the previous value", "value", oldValue);
        assertEquals("Map should reflect the new value after setValue", "newValue", map.get("key"));
        assertEquals("Entry should reflect the new value after setValue", "newValue", entry.getValue());
    }
}
