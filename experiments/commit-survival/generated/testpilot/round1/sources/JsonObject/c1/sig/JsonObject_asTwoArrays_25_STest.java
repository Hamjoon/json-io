package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import java.util.Map;
import static org.junit.Assert.*;

public class JsonObject_asTwoArrays_25_STest {

    @Test
    public void testAsTwoArrays() {
        // Arrange – create a JsonObject with a known insertion order
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("first", 10);
        jsonObject.put("second", "value");
        jsonObject.put("third", null);

        // Act – obtain the two‑array representation
        Map.Entry<Object[], Object[]> entry = jsonObject.asTwoArrays();

        // Assert – entry is not null and contains parallel arrays of the correct size
        assertNotNull("asTwoArrays() should not return null", entry);
        Object[] keys = entry.getKey();
        Object[] values = entry.getValue();

        assertEquals("Key array length should match map size", 3, keys.length);
        assertEquals("Value array length should match map size", 3, values.length);

        // Assert – order of keys and values matches insertion order
        assertArrayEquals("Keys should be in insertion order",
                new Object[]{"first", "second", "third"}, keys);
        assertArrayEquals("Values should correspond to keys in insertion order",
                new Object[]{10, "value", null}, values);

        // Assert – the returned arrays are copies, not the internal storage
        keys[0] = "modifiedKey";
        values[0] = 999;
        // The original JsonObject must remain unchanged
        assertEquals("first", jsonObject.keySet().iterator().next());
        assertEquals(10, jsonObject.get("first"));
    }
}
