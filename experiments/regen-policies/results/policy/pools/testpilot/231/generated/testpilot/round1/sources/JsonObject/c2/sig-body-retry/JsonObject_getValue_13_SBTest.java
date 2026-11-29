package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code getValue()} method of {@link JsonObject}.
 *
 * The implementation of {@code getValue()} simply returns the entry stored under the
 * {@code "@value"} key in the internal {@code jsonStore} map.  This test creates a fresh
 * {@code JsonObject}, injects a custom {@code jsonStore} map via reflection, populates
 * it with a known value under the correct key, and then verifies that {@code getValue()}
 * returns that value.
 */
public class JsonObject_getValue_13_SBTest {

    @Test
    public void testGetValue() throws Exception {
        // Create an empty JsonObject instance.
        JsonObject jsonObject = new JsonObject();

        // The key used by JsonObject to store the actual value is the literal "@value".
        // (In the library this is defined as a constant, but it is not accessible via
        // reflection in the current version, so we use the literal directly.)
        final String VALUE_KEY = "@value";

        // Build a map that mimics the internal jsonStore and put a test value under the VALUE key.
        Map<String, Object> fakeStore = new HashMap<>();
        String expected = "the‑expected‑value";
        fakeStore.put(VALUE_KEY, expected);

        // Replace the private jsonStore field of the JsonObject with our fake map.
        Field storeField = JsonObject.class.getDeclaredField("jsonStore");
        storeField.setAccessible(true);
        storeField.set(jsonObject, fakeStore);

        // Invoke the method under test.
        Object actual = jsonObject.getValue();

        // Verify that the returned object is exactly the one we placed in the map.
        assertEquals("JsonObject.getValue() should return the object stored under the VALUE key",
                     expected, actual);
    }
}
