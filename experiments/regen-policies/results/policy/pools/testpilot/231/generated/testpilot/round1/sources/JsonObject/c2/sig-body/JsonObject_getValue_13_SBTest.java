package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code getValue()} method of {@link JsonObject}.
 *
 * The implementation of {@code getValue()} simply returns the entry stored under the
 * {@code VALUE} key in the internal {@code jsonStore} map.  This test creates a fresh
 * {@code JsonObject}, injects a custom {@code jsonStore} map via reflection, populates
 * it with a known value under the correct key, and then verifies that {@code getValue()}
 * returns that value.
 */
public class JsonObject_getValue_13_SBTest {

    @Test
    public void testGetValue() throws Exception {
        // Create an empty JsonObject instance.
        JsonObject jsonObject = new JsonObject();

        // Obtain the private static constant that represents the key used for the value.
        Field valueKeyField = JsonObject.class.getDeclaredField("VALUE");
        valueKeyField.setAccessible(true);
        String valueKey = (String) valueKeyField.get(null);   // static field, so instance is null

        // Build a map that mimics the internal jsonStore and put a test value under the VALUE key.
        Map<String, Object> fakeStore = new HashMap<>();
        String expected = "the‑expected‑value";
        fakeStore.put(valueKey, expected);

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
