package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_getId_15_STest {

    @Test
    public void testGetId() {
        // Arrange: create a JsonValue with a known id.
        // The JsonValue constructor (Object value, long id) is public in json‑io.
        JsonValue jsonValue = new JsonValue("sample", 42L);

        // Act: retrieve the id.
        long actualId = jsonValue.getId();

        // Assert: the id returned matches the one supplied to the constructor.
        assertEquals("The id returned by getId() should match the constructor argument", 42L, actualId);
    }
}
