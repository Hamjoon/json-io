package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Type;

/**
 * Tests for {@link JsonValue#setType(Type)}.
 */
public class JsonValue_setType_12_STest {

    @Test
    public void testSetType() {
        // Arrange: create a JsonValue instance and a Type to set.
        JsonValue jsonValue = new JsonValue();
        Type expectedType = String.class;

        // Act: set the type on the JsonValue.
        jsonValue.setType(expectedType);

        // Assert: the type stored inside JsonValue matches the one we set.
        assertEquals("The type should be set to String.class", expectedType, jsonValue.getType());

        // Additional check: setting the type to null should clear the stored type.
        jsonValue.setType(null);
        assertNull("The type should be null after setting null", jsonValue.getType());
    }
}
