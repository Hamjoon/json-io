package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.CoreMatchers.equalTo;

import java.util.Map;
import java.util.Set;
import java.lang.reflect.Field;

/**
 * Tests for {@link SingletonMap#entrySet()}.
 */
public class SingletonMap_entrySet_12_SBTest {

    @Test
    public void testEntrySet() throws Exception {
        // -------------------------------------------------
        // 1. Empty map – the internal key is UNINITIALIZED
        // -------------------------------------------------
        SingletonMap<String, Integer> emptyMap = new SingletonMap<>();
        Set<Map.Entry<String, Integer>> emptySet = emptyMap.entrySet();
        assertThat("Empty map should return an empty set", emptySet, Matchers.empty());

        // -------------------------------------------------
        // 2. Non‑empty map – created via public constructor
        // -------------------------------------------------
        SingletonMap<String, Integer> map = new SingletonMap<>("alpha", 42);
        Set<Map.Entry<String, Integer>> set = map.entrySet();

        // The set must contain exactly one entry
        assertThat("Non‑empty map should return a singleton set", set, Matchers.hasSize(1));

        // Retrieve the sole entry
        Map.Entry<String, Integer> entry = set.iterator().next();

        // Verify key and value are as expected
        assertEquals("Entry key must match the map key", "alpha", entry.getKey());
        assertEquals("Entry value must match the map value", Integer.valueOf(42), entry.getValue());

        // -------------------------------------------------
        // 3. Mutating the entry via setValue()
        // -------------------------------------------------
        Integer oldValue = entry.setValue(99);
        assertEquals("setValue must return the previous value", Integer.valueOf(42), oldValue);
        assertEquals("Entry value must be updated after setValue", Integer.valueOf(99), entry.getValue());

        // The underlying map must also reflect the new value.
        // Since SingletonMap does not expose a get() method in the snippet,
        // we read the private 'value' field via reflection.
        Field valueField = SingletonMap.class.getDeclaredField("value");
        valueField.setAccessible(true);
        Object internalValue = valueField.get(map);
        assertEquals("Underlying map value must be updated", Integer.valueOf(99), internalValue);

        // The set should still contain exactly one element after mutation
        assertThat("Set size must remain 1 after mutation", map.entrySet(), Matchers.hasSize(1));

        // -------------------------------------------------
        // 4. Verify that the entry returned by entrySet()
        //    is equal on subsequent calls (identity is not required).
        // -------------------------------------------------
        Map.Entry<String, Integer> entryAgain = map.entrySet().iterator().next();
        assertThat("Subsequent entrySet calls should return an equal entry",
                entry, equalTo(entryAgain));
    }
}
