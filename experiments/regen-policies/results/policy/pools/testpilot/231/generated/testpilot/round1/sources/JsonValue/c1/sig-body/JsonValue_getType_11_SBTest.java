package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_getType_11_SBTest {

    @Test
    public void testGetType() {
        // Arrange: create a JsonValue with a known Type
        JsonValue jsonValue = new JsonValue(JsonValue.Type.STRING, "sample text");

        // Act: retrieve the type via the getter
        JsonValue.Type actualType = jsonValue.getType();

        // Assert: the returned type matches the one supplied to the constructor
        assertEquals(JsonValue.Type.STRING, actualType);
    }
}
