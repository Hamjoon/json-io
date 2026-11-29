package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_setItems_6_STest {

    @Test
    public void testSetItems() {
        // Arrange: create a JsonObject and an array of mixed objects
        JsonObject jsonObject = new JsonObject();
        Object[] original = new Object[] { "alpha", 42, true, null };

        // Act: set the items on the JsonObject
        jsonObject.setItems(original);

        // Assert: the items stored inside the JsonObject should be the same as the original array
        // (the contract of setItems is to keep a reference to the supplied array)
        Object[] retrieved = jsonObject.getItems();
        assertNotNull("Items should not be null after setItems", retrieved);
        assertSame("The stored array should be the same instance that was passed in", original, retrieved);
        assertArrayEquals("The stored array contents should match the original", original, retrieved);

        // Additional check: setting items to null should clear the internal array
        jsonObject.setItems(null);
        assertNull("Items should be null after setting null", jsonObject.getItems());
    }
}
