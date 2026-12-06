package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import java.util.Map;
import static org.junit.Assert.*;

public class JsonObject_asTwoArrays_26_SDTest {

    @Test
    public void testAsTwoArrays() {
        // Arrange: create a JsonObject with a known insertion order
        JsonObject json = new JsonObject();
        json.put("first", 1);
        json.put("second", 2);
        json.put("third", 3);

        // Act: obtain the two‑array representation
        Map.Entry<Object[], Object[]> entry = json.asTwoArrays();

        // Assert: the key and value arrays have the correct length
        Object[] keys = entry.getKey();
        Object[] values = entry.getValue();
        assertEquals("Key array length should match number of entries", 3, keys.length);
        assertEquals("Value array length should match number of entries", 3, values.length);

        // Assert: the order of keys and values matches the insertion order
        assertArrayEquals("Keys should be in insertion order",
                new Object[]{"first", "second", "third"}, keys);
        assertArrayEquals("Values should correspond to the keys in insertion order",
                new Object[]{1, 2, 3}, values);

        // Additional sanity check: the JsonObject still reports the correct size
        assertEquals("JsonObject size should remain unchanged after asTwoArrays()", 3, json.size());
    }
}
