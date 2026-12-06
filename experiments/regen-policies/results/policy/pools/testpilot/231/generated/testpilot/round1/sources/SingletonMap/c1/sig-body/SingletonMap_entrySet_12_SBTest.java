package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link SingletonMap#entrySet()}.
 */
public class SingletonMap_entrySet_12_SBTest {

    @Test
    public void testEntrySet() throws Exception {
        // ---------- 1. Empty map case ----------
        // Create a fresh SingletonMap – its internal key should be the UNINITIALIZED sentinel.
        SingletonMap<Object, Object> emptyMap = new SingletonMap<>();

        // Verify that entrySet returns an empty set when the map is uninitialized.
        Set<Map.Entry<Object, Object>> emptySet = emptyMap.entrySet();
        assertTrue("entrySet should be empty for an uninitialized map", emptySet.isEmpty());

        // ---------- 2. Populated map case ----------
        // Create another instance that we will populate via reflection.
        SingletonMap<Object, Object> map = new SingletonMap<>();

        // Access the private fields 'key' and 'value' of SingletonMap.
        Class<?> clazz = SingletonMap.class;
        Field keyField = clazz.getDeclaredField("key");
        Field valueField = clazz.getDeclaredField("value");
        keyField.setAccessible(true);
        valueField.setAccessible(true);

        // Populate the map with a key/value pair.
        Object testKey = "myKey";
        Object testValue = "myValue";
        keyField.set(map, testKey);
        valueField.set(map, testValue);

        // Retrieve the entry set and verify it contains exactly one entry.
        Set<Map.Entry<Object, Object>> entrySet = map.entrySet();
        assertThat("entrySet should contain exactly one entry after initialization",
                entrySet, Matchers.hasSize(1));

        // Extract the sole entry.
        Map.Entry<Object, Object> entry = entrySet.iterator().next();

        // Verify key and value are as expected.
        assertEquals("Entry key should match the map's key", testKey, entry.getKey());
        assertEquals("Entry value should match the map's value", testValue, entry.getValue());

        // Test setValue – it should return the old value and update the map's internal value.
        Object newValue = "newValue";
        Object oldValue = entry.setValue(newValue);
        assertEquals("setValue should return the previous value", testValue, oldValue);
        assertEquals("Map's internal value should be updated after setValue",
                newValue, valueField.get(map));

        // Ensure the entry set still reports a single entry after mutation.
        assertThat("entrySet should still contain exactly one entry after setValue",
                map.entrySet(), Matchers.hasSize(1));
    }
}
