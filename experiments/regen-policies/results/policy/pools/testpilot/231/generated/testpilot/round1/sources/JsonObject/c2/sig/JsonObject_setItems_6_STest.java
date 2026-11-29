package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_setItems_6_STest {

    @Test
    public void testSetItems() {
        // Create a JsonObject instance
        JsonObject jsonObject = new JsonObject();

        // Prepare an array of mixed objects
        Object[] originalArray = new Object[] { "string", 42, Boolean.TRUE };

        // Set the items array
        jsonObject.setItems(originalArray);

        // Verify that getItems returns the same reference (the implementation stores the reference directly)
        assertSame("The items array should be the same reference that was set", originalArray, jsonObject.getItems());

        // Verify that the contents are exactly as expected
        assertArrayEquals("The items array contents should match the original array", originalArray, jsonObject.getItems());

        // Changing the original array should be reflected in the JsonObject (since the reference is stored)
        originalArray[0] = "changed";
        assertEquals("Changed value should be visible through JsonObject", "changed", jsonObject.getItems()[0]);

        // Setting items to null should clear the internal array
        jsonObject.setItems(null);
        assertNull("Items should be null after setting null", jsonObject.getItems());
    }
}
