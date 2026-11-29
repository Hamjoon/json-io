package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.AbstractMap;
import java.util.Map;

/**
 * Tests for {@link JsonObject#getItems()}.
 */
public class JsonObject_getItems_5_STest {

    @Test
    public void testGetItems() {
        // Arrange: create a JsonObject and populate it with known entries.
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("alpha", 42);
        jsonObject.put("beta", "delta");

        // Act: retrieve the items array.
        Object[] items = jsonObject.getItems();

        // Assert: the array should contain exactly two Map.Entry objects in insertion order.
        assertEquals("Unexpected number of items returned", 2, items.length);

        // Build the expected entries.
        Map.Entry<String, Object> expectedFirst = new AbstractMap.SimpleEntry<>("alpha", 42);
        Map.Entry<String, Object> expectedSecond = new AbstractMap.SimpleEntry<>("beta", "delta");

        // Verify each entry matches the expected key/value pair.
        assertTrue("First element is not a Map.Entry", items[0] instanceof Map.Entry);
        assertTrue("Second element is not a Map.Entry", items[1] instanceof Map.Entry);

        @SuppressWarnings("unchecked")
        Map.Entry<String, Object> actualFirst = (Map.Entry<String, Object>) items[0];
        @SuppressWarnings("unchecked")
        Map.Entry<String, Object> actualSecond = (Map.Entry<String, Object>) items[1];

        assertEquals("First entry does not match expected", expectedFirst, actualFirst);
        assertEquals("Second entry does not match expected", expectedSecond, actualSecond);
    }
}
