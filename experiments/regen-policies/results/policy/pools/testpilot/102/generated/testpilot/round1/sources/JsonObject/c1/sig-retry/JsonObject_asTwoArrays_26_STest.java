package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class JsonObject_asTwoArrays_26_STest {

    @Test
    public void testAsTwoArrays() {
        // Arrange – create a JsonObject with a known insertion order
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("alpha", 1);
        jsonObject.put("beta", 2);
        jsonObject.put("gamma", 3);

        // Act – obtain the two‑array representation
        Map.Entry<Object[], Object[]> entry = jsonObject.asTwoArrays();

        // Assert – entry itself must not be null
        assertNotNull("Entry returned by asTwoArrays() must not be null", entry);

        // Extract the key and value arrays
        Object[] keys = entry.getKey();
        Object[] values = entry.getValue();

        // Verify array lengths
        assertEquals("Key array length should match number of entries", 3, keys.length);
        assertEquals("Value array length should match number of entries", 3, values.length);

        // Verify that the order of keys and values matches insertion order
        assertArrayEquals("Keys should be in insertion order",
                new Object[]{"alpha", "beta", "gamma"}, keys);
        assertArrayEquals("Values should correspond to the keys in insertion order",
                new Object[]{1, 2, 3}, values);

        // Verify that the returned arrays are copies – mutating them must not affect the original JsonObject
        keys[0] = "modifiedKey";
        values[0] = 999;

        // The JsonObject should still contain its original entries.
        // The asTwoArrays() method does **not** modify the JsonObject, so we assert the original data is intact.
        assertTrue("Original JsonObject must still contain key 'alpha'", jsonObject.containsKey("alpha"));
        assertEquals("Original JsonObject must retain original value for 'alpha'", 1, jsonObject.get("alpha"));
        assertFalse("Modified key array must not affect JsonObject's key set",
                jsonObject.containsKey("modifiedKey"));
    }
}
