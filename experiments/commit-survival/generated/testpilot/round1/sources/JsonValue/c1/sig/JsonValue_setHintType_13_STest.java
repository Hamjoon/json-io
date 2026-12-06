package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonValue#setHintType(Class)}.
 */
public class JsonValue_setHintType_13_STest {

    @Test
    public void testSetHintType() throws Exception {
        // Arrange: create a JsonValue instance with a simple payload
        JsonValue jsonValue = new JsonValue("payload");

        // Act: set a hint type
        jsonValue.setHintType(String.class);

        // Assert: the private field "hintType" should now hold String.class
        Field hintField = JsonValue.class.getDeclaredField("hintType");
        hintField.setAccessible(true);
        Object storedHint = hintField.get(jsonValue);
        assertEquals("Hint type should be set to String.class", String.class, storedHint);

        // Act: clear the hint type by passing null
        jsonValue.setHintType(null);

        // Assert: the hint type field should now be null
        storedHint = hintField.get(jsonValue);
        assertNull("Hint type should be cleared (null) after setting null", storedHint);
    }
}
