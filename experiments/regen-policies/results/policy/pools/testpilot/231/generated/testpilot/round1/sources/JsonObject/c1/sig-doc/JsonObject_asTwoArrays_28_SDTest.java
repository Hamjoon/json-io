package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import java.util.Map;
import static org.junit.Assert.*;

public class JsonObject_asTwoArrays_28_SDTest {

    @Test
    public void testAsTwoArrays() {
        // Arrange: create a JsonObject and populate it with a few entries.
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("first", 10);
        jsonObject.put("second", 20);
        jsonObject.put("third", 30);

        // Act: invoke the method under test.
        Map.Entry<Object[], Object[]> entry = jsonObject.asTwoArrays();

        // Assert: the returned entry must contain parallel arrays of keys and values.
        assertNotNull("Entry should not be null", entry);
        Object[] keys = entry.getKey();
        Object[] values = entry.getValue();

        assertNotNull("Keys array should not be null", keys);
        assertNotNull("Values array should not be null", values);
        assertEquals("Number of keys should match number of entries", 3, keys.length);
        assertEquals("Number of values should match number of entries", 3, values.length);

        // Verify the content and order (JsonObject preserves insertion order).
        assertArrayEquals(new Object[]{"first", "second", "third"}, keys);
        assertArrayEquals(new Object[]{10, 20, 30}, values);

        // The JsonObject should still behave like a normal map after the side‑effect.
        assertEquals(3, jsonObject.size());
        assertEquals(10, jsonObject.get("first"));
        assertEquals(20, jsonObject.get("second"));
        assertEquals(30, jsonObject.get("third"));
    }
}
