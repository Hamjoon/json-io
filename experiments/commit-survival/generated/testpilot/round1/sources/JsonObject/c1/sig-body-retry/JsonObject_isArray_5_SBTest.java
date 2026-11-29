package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link JsonObject#isArray()}.
 *
 * The original test attempted to set the private fields {@code target} and {@code javaType}
 * via reflection, but those fields are named {@code targetObject} and {@code javaType}
 * in the current version of {@link JsonObject}.  Rather than rely on reflection (which
 * is fragile across library versions), this test now uses the public constructor
 * {@link JsonObject#JsonObject(Object, Class)} to initialise the internal state.
 *
 * For the cases where the internal state is {@code null} we still need a default
 * {@code JsonObject} instance and manipulate the underlying map directly (the map
 * is the public API of {@code JsonObject} because it extends {@code LinkedHashMap}).
 */
public class JsonObject_isArray_5_SBTest {

    /**
     * Verify the behaviour of {@link JsonObject#isArray()} under a variety of
     * internal configurations.
     */
    @Test
    public void testIsArray() {
        // 1. target is a non‑null array instance -> true
        JsonObject jo1 = new JsonObject(new int[]{1, 2, 3}, null);
        assertTrue("Non‑null array target should be reported as array", jo1.isArray());

        // 2. target is a non‑null non‑array instance -> false
        JsonObject jo2 = new JsonObject("not an array", null);
        assertFalse("Non‑array target should be reported as not array", jo2.isArray());

        // 3. target == null, javaType is an array class -> true
        JsonObject jo3 = new JsonObject(null, String[].class);
        assertTrue("javaType that is an array should be reported as array", jo3.isArray());

        // 4. target == null, javaType is a non‑array class -> false
        JsonObject jo4 = new JsonObject(null, String.class);
        assertFalse("javaType that is not an array should be reported as not array", jo4.isArray());

        // 5. target == null, javaType == null, map contains ITEMS only -> true
        JsonObject jo5 = new JsonObject();
        jo5.put(JsonObject.ITEMS, new Object());   // the constant name is "items"
        assertTrue("Map with only ITEMS should be reported as array", jo5.isArray());

        // 6. target == null, javaType == null, map contains both ITEMS and KEYS -> false
        JsonObject jo6 = new JsonObject();
        jo6.put(JsonObject.ITEMS, new Object());
        jo6.put(JsonObject.KEYS, new Object());    // the constant name is "keys"
        assertFalse("Map with both ITEMS and KEYS should be reported as not array", jo6.isArray());
    }
}
