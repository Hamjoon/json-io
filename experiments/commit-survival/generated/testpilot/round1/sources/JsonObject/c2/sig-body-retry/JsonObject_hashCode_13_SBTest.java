package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;
import java.lang.reflect.Field;

/**
 * Tests the {@code JsonObject#hashCode()} implementation.
 *
 * The test verifies that:
 * <ul>
 *   <li>The first call computes the hash based on the underlying {@code jsonStore}.</li>
 *   <li>The computed hash is cached in the private {@code hash} field.</li>
 *   <li>Subsequent calls return the cached value (i.e., the method is idempotent).</li>
 * </ul>
 */
public class JsonObject_hashCode_13_SBTest {

    @Test
    public void testHashCode() throws Exception {
        // --------------------------------------------------------------------
        // 1. Prepare a simple JSON object backed by a regular Java Map.
        // --------------------------------------------------------------------
        Map<String, Integer> backingMap = new LinkedHashMap<>();
        backingMap.put("one", 1);
        backingMap.put("two", 2);
        backingMap.put("three", 3);

        // JsonObject does not expose a constructor that accepts a Map, so we
        // instantiate it with the no‑arg constructor and inject the map via
        // reflection.
        JsonObject jsonObject = new JsonObject();

        Field storeField = JsonObject.class.getDeclaredField("jsonStore");
        storeField.setAccessible(true);
        storeField.set(jsonObject, backingMap);

        // --------------------------------------------------------------------
        // 2. Verify the private cache field "hash" is initially zero (default int value).
        // --------------------------------------------------------------------
        Field hashField = JsonObject.class.getDeclaredField("hash");
        hashField.setAccessible(true);
        assertEquals("Cache field 'hash' should be 0 before first call",
                0, hashField.getInt(jsonObject));

        // --------------------------------------------------------------------
        // 3. First invocation – should compute the hash from jsonStore.
        // --------------------------------------------------------------------
        int firstHash = jsonObject.hashCode();

        // The underlying jsonStore is the map we supplied; its hashCode must match.
        Object jsonStore = storeField.get(jsonObject);
        assertTrue("jsonStore should be the map we supplied", jsonStore instanceof Map);
        assertEquals("hashCode should equal the backing map's hashCode",
                backingMap.hashCode(), firstHash);

        // The cache field must now contain the computed value.
        int cached = hashField.getInt(jsonObject);
        assertEquals("Cached hash must equal the value returned by hashCode()",
                firstHash, cached);

        // --------------------------------------------------------------------
        // 4. Second invocation – should return the cached value without recomputation.
        // --------------------------------------------------------------------
        int secondHash = jsonObject.hashCode();
        assertEquals("Subsequent hashCode calls must return the same value",
                firstHash, secondHash);
    }
}
