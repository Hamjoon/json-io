package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonObject#setValue(Object)}.
 */
public class JsonObject_setValue_12_STest {

    @Test
    public void testSetValue() throws Exception {
        // Arrange: create a fresh JsonObject instance
        JsonObject jsonObject = new JsonObject();

        // Act & Assert: set a non‑null value and verify the internal field is updated
        String firstValue = "first";
        jsonObject.setValue(firstValue);
        Field valueField = JsonObject.class.getDeclaredField("value");
        valueField.setAccessible(true);
        Object storedValue = valueField.get(jsonObject);
        assertEquals("The stored value should match the value set via setValue()", firstValue, storedValue);

        // Act & Assert: set a null value and verify the internal field becomes null
        jsonObject.setValue(null);
        storedValue = valueField.get(jsonObject);
        assertNull("The stored value should be null after setting null via setValue()", storedValue);
    }
}
