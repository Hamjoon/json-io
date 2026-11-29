package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonString;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_getId_15_STest {

    @Test
    public void testGetId() {
        // Arrange: create a concrete JsonValue (JsonString) with a known id.
        JsonString jsonValue = new JsonString("sample", 42L);

        // Act: retrieve the id.
        long actualId = jsonValue.getId();

        // Assert: the id returned matches the one supplied to the constructor.
        assertEquals("The id returned by getId() should match the constructor argument", 42L, actualId);
    }
}
