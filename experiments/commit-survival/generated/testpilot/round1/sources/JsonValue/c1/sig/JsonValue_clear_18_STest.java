package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class JsonValue_clear_18_STest {

    @Test
    public void testClear() throws Exception {
        // Arrange: create a JsonValue with a non‑null value
        JsonValue jsonValue = new JsonValue("initial");

        // Verify the internal 'value' field is set before clear()
        Field valueField = JsonValue.class.getDeclaredField("value");
        valueField.setAccessible(true);
        assertEquals("initial", valueField.get(jsonValue));

        // Verify the internal 'type' field is set (it should be String.class)
        Field typeField = JsonValue.class.getDeclaredField("type");
        typeField.setAccessible(true);
        assertEquals(String.class, typeField.get(jsonValue));

        // Act: clear the JsonValue
        jsonValue.clear();

        // Assert: after clear() both fields must be null
        assertNull("value should be null after clear()", valueField.get(jsonValue));
        assertNull("type should be null after clear()", typeField.get(jsonValue));
    }
}
