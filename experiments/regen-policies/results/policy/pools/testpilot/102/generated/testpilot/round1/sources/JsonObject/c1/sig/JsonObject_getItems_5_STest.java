package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_getItems_5_STest {

    @Test
    public void testGetItems() {
        // Create an empty JsonObject and verify that getItems returns an empty array
        JsonObject emptyObj = new JsonObject();
        Object[] emptyItems = emptyObj.getItems();
        assertNotNull("Empty items array should not be null", emptyItems);
        assertEquals("Empty JsonObject should return an array of length 0", 0, emptyItems.length);

        // Populate the JsonObject with several entries, including a null value
        JsonObject json = new JsonObject();
        json.put("alpha", 123);
        json.put("beta", "value");
        json.put("gamma", null);

        // Retrieve the items array
        Object[] items = json.getItems();
        assertNotNull("Items array should not be null after adding entries", items);
        assertEquals("JsonObject should contain three items", 3, items.length);

        // Verify that the items are returned in insertion order and contain the correct key/value pairs
        JsonObject.Item item0 = (JsonObject.Item) items[0];
        assertEquals("First item's key should be 'alpha'", "alpha", item0.getKey());
        assertEquals("First item's value should be 123", 123, item0.getValue());

        JsonObject.Item item1 = (JsonObject.Item) items[1];
        assertEquals("Second item's key should be 'beta'", "beta", item1.getKey());
        assertEquals("Second item's value should be 'value'", "value", item1.getValue());

        JsonObject.Item item2 = (JsonObject.Item) items[2];
        assertEquals("Third item's key should be 'gamma'", "gamma", item2.getKey());
        assertNull("Third item's value should be null", item2.getValue());
    }
}
