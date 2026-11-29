package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import java.util.Map;
import static org.junit.Assert.*;

public class JsonObject_asTwoArrays_28_STest {

    @Test
    public void testAsTwoArrays() {
        // Arrange: create a JsonObject with a known insertion order
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("a", 1);
        jsonObject.put("b", "two");
        jsonObject.put("c", null);

        // Act: obtain the two‑array representation
        Map.Entry<Object[], Object[]> entry = jsonObject.asTwoArrays();

        // Assert: entry is not null
        assertNotNull("Entry returned by asTwoArrays() must not be null", entry);

        // Extract the key and value arrays
        Object[] keys = entry.getKey();
        Object[] values = entry.getValue();

        // Verify the size matches the map size
        assertEquals("Key array length should match map size", jsonObject.size(), keys.length);
        assertEquals("Value array length should match map size", jsonObject.size(), values.length);

        // Verify the order and content of the key array
        assertArrayEquals("Key array content is incorrect",
                new Object[] { "a", "b", "c" }, keys);

        // Verify the order and content of the value array
        assertArrayEquals("Value array content is incorrect",
                new Object[] { 1, "two", null }, values);
    }
}
