package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonObject#getValue()}.
 */
public class JsonObject_getValue_13_SBTest {

    @Test
    public void testGetValue() throws Exception {
        // Create a fresh JsonObject instance (uses the default constructor)
        JsonObject jsonObject = new JsonObject();

        // --------------------------------------------------------------------
        // Use reflection to obtain the private static key that JsonObject uses
        // to store the "value" entry inside its internal jsonStore map.
        // --------------------------------------------------------------------
        Field valueKeyField = JsonObject.class.getDeclaredField("VALUE");
        valueKeyField.setAccessible(true);
        String valueKey = (String) valueKeyField.get(null); // static field, so instance is null

        // --------------------------------------------------------------------
        // Replace the private jsonStore map with a test‑controlled map.
        // --------------------------------------------------------------------
        Field storeField = JsonObject.class.getDeclaredField("jsonStore");
        storeField.setAccessible(true);
        Map<String, Object> testStore = new HashMap<>();
        storeField.set(jsonObject, testStore);

        // --------------------------------------------------------------------
        // 1) Verify that a value stored under the VALUE key is returned.
        // --------------------------------------------------------------------
        String expected = "myTestValue";
        testStore.put(valueKey, expected);
        assertEquals("getValue() should return the object stored under the VALUE key",
                     expected, jsonObject.getValue());

        // --------------------------------------------------------------------
        // 2) Verify that when the VALUE key is absent, getValue() returns null.
        // --------------------------------------------------------------------
        testStore.remove(valueKey);
        assertNull("getValue() should return null when the VALUE key is not present",
                   jsonObject.getValue());
    }
}
