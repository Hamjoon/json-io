package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import java.util.Map;
import static org.junit.Assert.*;

public class JsonObject_asTwoArrays_28_STest {

    @Test
    public void testAsTwoArrays() {
        // Arrange – create a JsonObject with a mixture of key/value types, including a null value
        JsonObject json = new JsonObject();
        json.put("first", 100);
        json.put("second", null);
        json.put(3, "third");

        // Act – obtain the two‑array representation
        Map.Entry<Object[], Object[]> entry = json.asTwoArrays();

        // Assert – the entry itself must not be null
        assertNotNull("Entry returned by asTwoArrays() must not be null", entry);

        // Extract the key and value arrays
        Object[] keys = entry.getKey();
        Object[] values = entry.getValue();

        // Verify array lengths match the number of entries in the JsonObject
        assertEquals("Key array length should match JsonObject size", json.size(), keys.length);
        assertEquals("Value array length should match JsonObject size", json.size(), values.length);

        // Verify ordering (JsonObject preserves insertion order)
        assertEquals("first", keys[0]);
        assertEquals(100, values[0]);

        assertEquals("second", keys[1]);
        assertNull("Value for key 'second' should be null", values[1]);

        assertEquals(3, keys[2]);
        assertEquals("third", values[2]);

        // Verify that the returned arrays are independent copies
        // Changing the arrays must not affect the original JsonObject
        keys[0] = "changedKey";
        values[0] = 9999;

        assertEquals("first", json.keySet().iterator().next());
        assertEquals(100, json.get("first"));
    }
}
