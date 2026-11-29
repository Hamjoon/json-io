package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link JsonObject#setItems(Object[])}.
 */
public class JsonObject_setItems_6_SBTest {

    @Test
    public void testSetItems() throws Exception {
        // Arrange
        JsonObject jsonObject = new JsonObject();

        // Use reflection to access the private fields we need to verify.
        Field itemsField = JsonObject.class.getDeclaredField("items");
        itemsField.setAccessible(true);
        Field hashField = JsonObject.class.getDeclaredField("hash");
        hashField.setAccessible(true);

        // -----------------------------------------------------------------
        // 1. Normal usage – provide a non‑null array.
        // -----------------------------------------------------------------
        Object[] sampleArray = new Object[] { "first", 2, true };
        jsonObject.setItems(sampleArray);

        // Verify that the internal 'items' reference now points to the same array.
        assertSame("The items field should reference the array passed to setItems",
                sampleArray, itemsField.get(jsonObject));

        // Verify that the hash cache has been cleared (set to null).
        assertNull("The hash field should be cleared (null) after setItems", hashField.get(jsonObject));

        // -----------------------------------------------------------------
        // 2. Error handling – passing a null array should throw JsonIoException.
        // -----------------------------------------------------------------
        try {
            jsonObject.setItems(null);
            fail("Expected JsonIoException when passing null to setItems");
        } catch (JsonIoException e) {
            assertEquals("Argument array cannot be null", e.getMessage());
        }

        // -----------------------------------------------------------------
        // 3. Ensure that after the exception the internal state has not been altered.
        // -----------------------------------------------------------------
        // The items field should still reference the original sampleArray.
        assertSame("The items field should remain unchanged after exception",
                sampleArray, itemsField.get(jsonObject));
        // The hash field should still be null.
        assertNull("The hash field should remain null after exception", hashField.get(jsonObject));
    }
}
