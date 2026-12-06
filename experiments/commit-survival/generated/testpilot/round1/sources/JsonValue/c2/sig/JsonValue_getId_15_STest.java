package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_getId_15_STest {

    @Test
    public void testGetId() {
        // Arrange: create a JsonValue with a known id.
        // The JsonValue constructor (Object value, long id) is used in json‑io.
        JsonValue jsonValue = new JsonValue(null, 12345L);

        // Act: retrieve the id via the getter.
        long actualId = jsonValue.getId();

        // Assert: the returned id must match the one supplied to the constructor.
        assertEquals("JsonValue#getId() should return the id supplied at construction",
                     12345L, actualId);
    }
}
