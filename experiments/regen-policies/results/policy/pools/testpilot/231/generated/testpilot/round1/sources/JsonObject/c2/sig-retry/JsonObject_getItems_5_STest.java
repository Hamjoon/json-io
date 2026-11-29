package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_getItems_5_STest {

    @Test
    public void testGetItems() {
        // Arrange: create a JsonObject and populate it with a few entries.
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("first", "value1");
        jsonObject.put("second", 42);
        jsonObject.put("third", true);

        // The internal items array is lazily created. 
        // Trigger its creation by accessing the keys (or any other map view).
        jsonObject.keySet();   // forces internal structures to be materialised

        // Act: retrieve the internal items array.
        Object[] items = jsonObject.getItems();

        // Assert: the array is not null, has the expected length,
        // and contains the values in the order they were inserted.
        assertNotNull("getItems() should not return null", items);
        assertEquals("Unexpected number of items returned", 3, items.length);
        assertArrayEquals("Items array does not match expected values",
                new Object[] { "value1", 42, true }, items);
    }
}
