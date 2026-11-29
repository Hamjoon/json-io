package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link JsonObject#setValue(Object)}.
 */
public class JsonObject_setValue_12_STest {

    @Test
    public void testSetValue() {
        // Arrange: create a fresh JsonObject instance
        JsonObject jsonObject = new JsonObject();

        // Act & Assert: set a non‑null value and verify the internal value is updated
        String firstValue = "first";
        jsonObject.setValue(firstValue);
        assertEquals("The stored value should match the value set via setValue()",
                     firstValue, jsonObject.getValue());

        // Act & Assert: set a null value and verify the internal value becomes null
        jsonObject.setValue(null);
        assertNull("The stored value should be null after setting null via setValue()",
                   jsonObject.getValue());
    }
}
