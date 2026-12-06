package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_getId_15_STest {

    @Test
    public void testGetId() {
        // Arrange: create a JsonValue with a known id
        long expectedId = 123456789L;
        JsonValue jsonValue = new JsonValue("sample value", expectedId);

        // Act: retrieve the id via the getter
        long actualId = jsonValue.getId();

        // Assert: the returned id matches the one supplied at construction
        assertEquals("JsonValue#getId() should return the id supplied to the constructor",
                     expectedId, actualId);
    }
}
