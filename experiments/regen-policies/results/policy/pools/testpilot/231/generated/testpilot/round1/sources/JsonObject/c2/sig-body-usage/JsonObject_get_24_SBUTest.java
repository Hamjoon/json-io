package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the {@link JsonObject#get(Object)} method.
 *
 * The test covers two execution paths:
 * 1. When the internal {@code keys} and {@code items} arrays are populated,
 *    the method should locate the value in those arrays.
 * 2. When the arrays are {@code null}, the method should delegate to the
 *    underlying {@code jsonStore} (the map implementation that {@code JsonObject}
 *    extends/contains).
 */
public class JsonObject_get_24_SBUTest {

    @Test
    public void testGet() throws Exception {
        // Create a fresh JsonObject instance.
        JsonObject jsonObject = new JsonObject();

        // --------------------------------------------------------------------
        // 1) Populate the private keys/items arrays via reflection.
        // --------------------------------------------------------------------
        Field keysField = JsonObject.class.getDeclaredField("keys");
        Field itemsField = JsonObject.class.getDeclaredField("items");
        keysField.setAccessible(true);
        itemsField.setAccessible(true);

        Object[] keys = new Object[] { "alpha", "beta" };
        Object[] items = new Object[] { 123, "xyz" };

        keysField.set(jsonObject, keys);
        itemsField.set(jsonObject, items);

        // Verify that get() finds values in the arrays.
        assertEquals(123, jsonObject.get("alpha"));
        assertEquals("xyz", jsonObject.get("beta"));
        // A key that is not present in the arrays should return null.
        assertNull(jsonObject.get("gamma"));

        // --------------------------------------------------------------------
        // 2) Clear the arrays so that get() must delegate to the internal map.
        // --------------------------------------------------------------------
        keysField.set(jsonObject, null);
        itemsField.set(jsonObject, null);

        // JsonObject implements Map, so we can use put() directly.
        jsonObject.put("delta", "valueDelta");

        // Now get() should retrieve the value from the map.
        assertEquals("valueDelta", jsonObject.get("delta"));
    }
}
