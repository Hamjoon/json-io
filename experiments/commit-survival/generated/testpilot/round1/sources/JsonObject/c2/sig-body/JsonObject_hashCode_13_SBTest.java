package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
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

        JsonObject jsonObject = new JsonObject(backingMap);

        // --------------------------------------------------------------------
        // 2. Verify the private cache field "hash" is initially null.
        // --------------------------------------------------------------------
        Field hashField = JsonObject.class.getDeclaredField("hash");
        hashField.setAccessible(true);
        assertNull("Cache field 'hash' should be null before first call", hashField.get(jsonObject));

        // --------------------------------------------------------------------
        // 3. First invocation – should compute the hash from jsonStore.
        // --------------------------------------------------------------------
        int firstHash = jsonObject.hashCode();

        // The underlying jsonStore is the map we passed in; its hashCode must match.
        Field storeField = JsonObject.class.getDeclaredField("jsonStore");
        storeField.setAccessible(true);
        Object jsonStore = storeField.get(jsonObject);
        assertTrue("jsonStore should be the map we supplied", jsonStore instanceof Map);
        assertEquals("hashCode should equal the backing map's hashCode", backingMap.hashCode(), firstHash);

        // The cache field must now contain the computed value.
        Object cached = hashField.get(jsonObject);
        assertNotNull("Cache field 'hash' should be populated after first call", cached);
        assertTrue("Cache field 'hash' should be an Integer", cached instanceof Integer);
        assertEquals("Cached hash must equal the value returned by hashCode()", firstHash, ((Integer) cached).intValue());

        // --------------------------------------------------------------------
        // 4. Second invocation – should return the cached value without recomputation.
        // --------------------------------------------------------------------
        int secondHash = jsonObject.hashCode();
        assertEquals("Subsequent hashCode calls must return the same value", firstHash, secondHash);
    }
}
