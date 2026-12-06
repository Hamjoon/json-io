package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import java.util.Map;
import static org.junit.Assert.*;

public class JsonObject_asTwoArrays_25_STest {

    @Test
    public void testAsTwoArrays() {
        // Arrange: create a JsonObject with a known insertion order, including a null value
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("first", "value1");
        jsonObject.put("second", null);
        jsonObject.put("third", 3);

        // Act: obtain the two‑array representation
        Map.Entry<Object[], Object[]> entry = jsonObject.asTwoArrays();

        // Assert: the entry itself is not null
        assertNotNull("The entry returned by asTwoArrays() must not be null", entry);

        // Extract the key and value arrays
        Object[] keys = entry.getKey();
        Object[] values = entry.getValue();

        // Verify the arrays have the expected length
        assertEquals("Key array length should match number of entries", 3, keys.length);
        assertEquals("Value array length should match number of entries", 3, values.length);

        // Verify the order of keys matches insertion order
        assertArrayEquals("Keys should be in insertion order",
                new Object[] { "first", "second", "third" }, keys);

        // Verify the corresponding values (including the null) are correct and ordered
        assertArrayEquals("Values should correspond to keys in insertion order",
                new Object[] { "value1", null, 3 }, values);
    }
}
