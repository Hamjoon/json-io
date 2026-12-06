package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class JsonObject_setItems_6_STest {

    @Test
    public void testSetItems() throws Exception {
        // Arrange: create a JsonObject and a sample array with diverse elements
        JsonObject jsonObject = new JsonObject();
        Object[] sampleArray = new Object[] {
                "string value",
                42,
                new JsonObject() // nested JsonObject to ensure complex objects are handled
        };

        // Act: set the items on the JsonObject
        jsonObject.setItems(sampleArray);

        // Use reflection to obtain the private 'items' field that stores the array
        Field itemsField = JsonObject.class.getDeclaredField("items");
        itemsField.setAccessible(true);
        Object stored = itemsField.get(jsonObject);

        // Assert: the stored field should be the same array instance we passed in
        assertSame("The items field should reference the exact array passed to setItems", sampleArray, stored);

        // Additional checks: verify the content of the stored array matches expectations
        Object[] storedArray = (Object[]) stored;
        assertEquals("Array length should match the input array length", sampleArray.length, storedArray.length);
        assertEquals("First element should be the string we supplied", "string value", storedArray[0]);
        assertEquals("Second element should be the integer we supplied", 42, storedArray[1]);
        assertTrue("Third element should be a JsonObject instance", storedArray[2] instanceof JsonObject);

        // Edge case: setting items to null should throw JsonIoException
        try {
            jsonObject.setItems(null);
            fail("Expected JsonIoException when setting items to null");
        } catch (JsonIoException e) {
            // Expected exception – test passes
        }
    }
}
