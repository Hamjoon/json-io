package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonObject_setItems_6_STest {

    @Test
    public void testSetItemsWithValidArray() {
        // Create a JsonObject instance
        JsonObject jsonObject = new JsonObject();

        // Prepare a sample array with mixed types
        Object[] originalArray = new Object[] { "string", 42, Boolean.TRUE };

        // Set the items on the JsonObject
        jsonObject.setItems(originalArray);

        // Retrieve the items back from the JsonObject
        Object[] retrievedArray = jsonObject.getItems();

        // Verify that the retrieved array is the same instance (setItems stores the reference)
        assertSame("The stored array should be the same instance as the one provided", originalArray, retrievedArray);

        // Verify that the contents are equal
        assertArrayEquals("The contents of the stored array should match the original", originalArray, retrievedArray);

        // Modify the original array after setting it and ensure the JsonObject reflects the change
        originalArray[0] = "modified";
        assertEquals("The JsonObject should reflect modifications to the original array reference",
                "modified", jsonObject.getItems()[0]);
    }

    @Test(expected = JsonIoException.class)
    public void testSetItemsWithNullThrowsException() {
        JsonObject jsonObject = new JsonObject();
        // This call is expected to throw JsonIoException because null arrays are not allowed
        jsonObject.setItems(null);
    }
}
